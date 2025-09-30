package com.example.userDirectoryManagement.specifications;
import com.example.userDirectoryManagement.entity.User;
import org.springframework.data.jpa.domain.Specification;
import jakarta.persistence.criteria.*;

public class UserSpecifications {
    public static Specification<User> hasUsername(String username) {
        if (username == null || username.isBlank()) return null;
        return (root, query, cb) -> cb.like(cb.lower(root.get("username")), "%" + username.toLowerCase() + "%");
    }
    public static Specification<User> hasEmail(String email) {
        if (email == null || email.isBlank()) return null;
        return (root, query, cb) -> cb.equal(cb.lower(root.get("email")), email.toLowerCase());
    }
    public static Specification<User> isActive(Boolean active) {
        if (active == null) return null;
        return (root, query, cb) -> cb.equal(root.get("active"), active);
    }
}
