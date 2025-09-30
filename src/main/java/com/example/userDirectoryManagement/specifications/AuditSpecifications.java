package com.example.userDirectoryManagement.specifications;
import org.springframework.data.jpa.domain.Specification;

import com.example.userDirectoryManagement.entity.AuditLog;

import java.time.Instant;

public class AuditSpecifications {

    public static Specification<AuditLog> filter(String actor, String action, Instant from, Instant to){
        return (root, query, cb) -> {
            var predicate = cb.conjunction();
            if(actor != null) predicate = cb.and(predicate, cb.equal(root.get("actor"), actor));
            if(action != null) predicate = cb.and(predicate, cb.equal(root.get("action"), action));
            if(from != null) predicate = cb.and(predicate, cb.greaterThanOrEqualTo(root.get("createdAt"), from));
            if(to != null) predicate = cb.and(predicate, cb.lessThanOrEqualTo(root.get("createdAt"), to));
            return predicate;
        };
    }
}

