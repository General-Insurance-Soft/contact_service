package app.g_agent.contact.repository;

import org.springframework.data.jpa.domain.Specification;

import app.g_agent.contact.model.Contact;

import jakarta.persistence.criteria.Predicate;

public class ContactSpecification {

    public static Specification<Contact> matchesKeyword(String keyword, int organizationId) {
        return (root, query, builder) -> {
            if ((keyword == null || keyword.trim().isEmpty())) {
                // Prevent returning all contacts
                return builder.disjunction();
            }

            Predicate orgPredicate = builder.equal(root.get("organizationId"), organizationId);

            if (keyword == null || keyword.trim().isEmpty()) {
                return orgPredicate;
            }

            String likeKeyword = "%" + keyword.toLowerCase() + "%";
            Predicate keywordPredicate = builder.or(
                    builder.like(builder.lower(root.get("firstName")), likeKeyword),
                    builder.like(builder.lower(root.get("secondName")), likeKeyword),
                    builder.like(builder.lower(root.get("lastName")), likeKeyword),
                    builder.like(builder.lower(root.get("email")), likeKeyword),
                    builder.like(builder.lower(root.get("phone")), likeKeyword),
                    builder.like(builder.lower(root.get("idNumber")), likeKeyword));

            return builder.and(orgPredicate, keywordPredicate);
        };
    }
}
