package app.g_agent.contact.service;

import java.net.URI;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;

import app.g_agent.contact.model.Contact;
import app.g_agent.contact.repository.ContactDocumentRepository;
import app.g_agent.contact.repository.ContactRepository;
import jakarta.servlet.http.HttpServletRequest;
import software.amazon.awssdk.auth.credentials.ProfileCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectResponse;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;

@Service
public class ContactDocumentService {

	private static final Logger logger = LoggerFactory.getLogger(ContactDocumentService.class);
	private static final Pattern ENDPOINT_PATTERN = Pattern.compile("https://s3\\.([a-z0-9-]+)\\.backblazeb2\\.com");
	private static final long MAX_FILE_SIZE = 10 * 1024 * 1024;

	@Value("${backblaze.s3.endpoint-url}")
	private String endpointUrl;

	@Value("${backblaze.s3.bucket-name}")
	private String bucketName;

	private final ContactRepository contactRepository;
	private final ContactDocumentRepository contactDocumentRepository;
	private final JwtService jwtService;

	public ContactDocumentService(ContactRepository contactRepository,
			ContactDocumentRepository contactDocumentRepository, JwtService jwtService) {
		this.contactRepository = contactRepository;
		this.contactDocumentRepository = contactDocumentRepository;
		this.jwtService = jwtService;
	}

	@Transactional(rollbackFor = Exception.class)
	public void uploadFiles(HttpServletRequest request, Long contactId, List<MultipartFile> files) throws Exception {
		if (files == null || files.isEmpty()) {
			return;
		}
		Long organizationId = getOrganizationId(request);
		Long updatedBy = getUserId(request);
		Contact contact = getContact(contactId, organizationId);
		Set<DocumentKind> uploadedTypes = new HashSet<>();
		List<UploadedContactDocument> uploadedDocuments = new ArrayList<>();

		try (S3Client s3 = createClient()) {
			try {
				for (MultipartFile file : files) {
					DocumentKind documentKind = getDocumentKind(file);
					validateUpload(file);
					if (!uploadedTypes.add(documentKind)) {
						throw new IllegalArgumentException("Only one file per contact document type may be uploaded.");
					}

					String oldUrl = documentKind == DocumentKind.PASSPORT_ID
							? contact.getIdCard()
							: contact.getKraCard();
					String oldVersionId = documentKind == DocumentKind.PASSPORT_ID
							? contact.getIdVersionId()
							: contact.getKraVersionId();
					String objectKey = organizationId + "/contact-service/" + contactId + "/"
							+ documentKind.folderName + "/"
							+ UUID.randomUUID() + getSafeExtension(file.getOriginalFilename());
					PutObjectResponse response = s3.putObject(
							PutObjectRequest.builder().bucket(bucketName).key(objectKey)
									.contentType(file.getContentType()).build(),
							software.amazon.awssdk.core.sync.RequestBody.fromBytes(file.getBytes()));
					uploadedDocuments.add(new UploadedContactDocument(documentKind, objectKey,
							endpointUrl + "/" + bucketName + "/" + objectKey, response.versionId(),
							oldUrl, oldVersionId));
				}

				for (UploadedContactDocument document : uploadedDocuments) {
					int updated = document.documentKind() == DocumentKind.PASSPORT_ID
							? contactDocumentRepository.updatePassportId(contactId, organizationId, document.fileUrl(),
									document.versionId(), updatedBy)
							: contactDocumentRepository.updateKraPin(contactId, organizationId, document.fileUrl(),
									document.versionId(), updatedBy);
					if (updated == 0) {
						throw new Exception("The contact cannot be found.");
					}
				}

				registerOldDocumentCleanup(uploadedDocuments);
			} catch (Exception exception) {
				for (UploadedContactDocument document : uploadedDocuments) {
					try {
						deleteObject(s3, document.objectKey(), document.versionId());
					} catch (Exception cleanupException) {
						exception.addSuppressed(cleanupException);
					}
				}
				throw exception;
			}
		}
	}

	public String createPresignedGetUrl(String fileUrl) {
		if (fileUrl == null || fileUrl.isBlank()) {
			return fileUrl;
		}

		Matcher matcher = ENDPOINT_PATTERN.matcher(endpointUrl.trim());
		if (!matcher.find()) {
			throw new IllegalStateException("Invalid Backblaze S3 endpoint URL.");
		}

		try (S3Presigner presigner = S3Presigner.builder()
				.endpointOverride(URI.create(endpointUrl))
				.region(Region.of(matcher.group(1)))
				.credentialsProvider(ProfileCredentialsProvider.create("gisca"))
				.build()) {
			GetObjectPresignRequest presignRequest = GetObjectPresignRequest.builder()
					.signatureDuration(Duration.ofMinutes(120))
					.getObjectRequest(GetObjectRequest.builder()
							.bucket(bucketName)
							.key(getObjectKey(fileUrl))
							.build())
					.build();
			return presigner.presignGetObject(presignRequest).url().toString();
		}
	}

	@Transactional(rollbackFor = Exception.class)
	public void deleteFile(HttpServletRequest request, Long contactId, String fileField) throws Exception {
		DocumentKind documentKind = switch (fileField) {
			case "id_card" -> DocumentKind.PASSPORT_ID;
			case "kra_number" -> DocumentKind.KRA_PIN;
			default -> throw new IllegalArgumentException("Unsupported contact file field.");
		};
		delete(request, contactId, documentKind);
	}

	private void delete(HttpServletRequest request, Long contactId, DocumentKind documentKind) throws Exception {
		Long organizationId = getOrganizationId(request);
		Long updatedBy = getUserId(request);
		Contact contact = getContact(contactId, organizationId);
		String fileUrl = documentKind == DocumentKind.PASSPORT_ID ? contact.getIdCard() : contact.getKraCard();
		String versionId = documentKind == DocumentKind.PASSPORT_ID
				? contact.getIdVersionId()
				: contact.getKraVersionId();
		if (fileUrl == null || fileUrl.isBlank()) {
			throw new Exception("The contact document does not exist.");
		}

		int updated = documentKind == DocumentKind.PASSPORT_ID
				? contactDocumentRepository.clearPassportId(contactId, organizationId, updatedBy)
				: contactDocumentRepository.clearKraPin(contactId, organizationId, updatedBy);
		if (updated == 0) {
			throw new Exception("The contact cannot be found.");
		}
		try (S3Client s3 = createClient()) {
			deleteObject(s3, fileUrl, versionId);
		}
	}

	private Contact getContact(Long contactId, Long organizationId) throws Exception {
		Optional<Contact> contact = contactRepository.getContactByIdAndOrganizationId(contactId, organizationId);
		return contact.orElseThrow(() -> new Exception("The contact cannot be found."));
	}

	private Long getOrganizationId(HttpServletRequest request) throws Exception {
		return Long.valueOf(jwtService.getTokenValue(jwtService.getJWT(request), "organization-id").toString());
	}

	private Long getUserId(HttpServletRequest request) throws Exception {
		return Long.valueOf(jwtService.getTokenValue(jwtService.getJWT(request), "user-id").toString());
	}

	private void validateUpload(MultipartFile file) {
		if (file == null || file.isEmpty()) {
			throw new IllegalArgumentException("A non-empty document file is required.");
		}
		if (file.getSize() > MAX_FILE_SIZE) {
			throw new IllegalArgumentException("Document files must not exceed 10 MB.");
		}
		String contentType = file.getContentType();
		if (contentType == null
				|| !(contentType.toLowerCase(Locale.ROOT).startsWith("image/")
						|| "application/pdf".equalsIgnoreCase(contentType))) {
			throw new IllegalArgumentException("Only image and PDF documents are supported.");
		}
	}

	private DocumentKind getDocumentKind(MultipartFile file) {
		String fileName = file.getOriginalFilename();
		if (fileName != null) {
			String normalizedFileName = fileName.toLowerCase(Locale.ROOT);
			if (normalizedFileName.contains("kra-pin")) {
				return DocumentKind.KRA_PIN;
			}
			if (normalizedFileName.contains("passport-id") || normalizedFileName.contains("passport")) {
				return DocumentKind.PASSPORT_ID;
			}
		}
		throw new IllegalArgumentException("File name must identify Passport-ID or KRA-Pin.");
	}

	private String getSafeExtension(String originalName) {
		if (originalName == null) {
			return "";
		}
		int dot = originalName.lastIndexOf('.');
		if (dot < 0 || dot == originalName.length() - 1) {
			return "";
		}
		String extension = originalName.substring(dot).toLowerCase(Locale.ROOT);
		return extension.matches("\\.[a-z0-9]{1,10}") ? extension : "";
	}

	private void deleteObject(S3Client s3, String objectKeyOrUrl, String versionId) {
		DeleteObjectRequest.Builder request = DeleteObjectRequest.builder().bucket(bucketName)
				.key(getObjectKey(objectKeyOrUrl));
		if (versionId != null && !versionId.isBlank()) {
			request.versionId(versionId);
		}
		s3.deleteObject(request.build());
	}

	private void registerOldDocumentCleanup(List<UploadedContactDocument> uploadedDocuments) {
		List<UploadedContactDocument> previousDocuments = uploadedDocuments.stream()
				.filter(document -> document.oldUrl() != null && !document.oldUrl().isBlank())
				.toList();
		if (previousDocuments.isEmpty()) {
			return;
		}

		TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
			@Override
			public void afterCommit() {
				try (S3Client s3 = createClient()) {
					for (UploadedContactDocument document : previousDocuments) {
						try {
							deleteObject(s3, document.oldUrl(), document.oldVersionId());
						} catch (Exception exception) {
							logger.error("Could not remove replaced contact document from object storage: {}",
									document.oldUrl(), exception);
						}
					}
				} catch (Exception exception) {
					logger.error("Could not initialize object storage while cleaning up replaced contact documents.",
							exception);
				}
			}
		});
	}

	private enum DocumentKind {
		PASSPORT_ID("Passport-ID"),
		KRA_PIN("KRA-Pin");

		private final String folderName;

		DocumentKind(String folderName) {
			this.folderName = folderName;
		}
	}

	private record UploadedContactDocument(DocumentKind documentKind, String objectKey, String fileUrl,
			String versionId,
			String oldUrl, String oldVersionId) {
	}

	private String getObjectKey(String fileUrl) {
		if (!fileUrl.contains("://")) {
			return fileUrl;
		}
		String bucketPath = "/" + bucketName + "/";
		int bucketIndex = fileUrl.indexOf(bucketPath);
		if (bucketIndex < 0) {
			throw new IllegalArgumentException("The stored document URL is invalid.");
		}
		return fileUrl.substring(bucketIndex + bucketPath.length());
	}

	private S3Client createClient() {
		Matcher matcher = ENDPOINT_PATTERN.matcher(endpointUrl.trim());
		if (!matcher.find()) {
			throw new IllegalStateException("Invalid Backblaze S3 endpoint URL.");
		}
		return S3Client.builder()
				.endpointOverride(URI.create(endpointUrl))
				.region(Region.of(matcher.group(1)))
				.credentialsProvider(ProfileCredentialsProvider.create("gisca"))
				.build();
	}
}
