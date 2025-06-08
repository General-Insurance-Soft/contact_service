package app.g_agent.contact.repository;

import org.springframework.data.jpa.domain.Specification;

import app.g_agent.contact.dto.ContactSearchRequest;
import app.g_agent.contact.model.Contact;

import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Root;

import java.util.ArrayList;
import java.util.List;

public class ContactSpecification {

    public static Specification<Contact> matchesKeyword(String keyword) {
        return (root, query, builder) -> {
            if (keyword == null || keyword.trim().isEmpty()) {
                // Prevent returning all contacts
                return builder.disjunction();
            }

            String likeKeyword = "%" + keyword.toLowerCase() + "%";

            return builder.or(
                    builder.like(builder.lower(root.get("firstName")), likeKeyword),
                    builder.like(builder.lower(root.get("secondName")), likeKeyword),
                    builder.like(builder.lower(root.get("lastName")), likeKeyword),
                    builder.like(builder.lower(root.get("email")), likeKeyword),
                    builder.like(builder.lower(root.get("phone")), likeKeyword),
                    builder.like(builder.lower(root.get("idNumber")), likeKeyword));
        };
    }
}
