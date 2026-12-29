package com.cems.server.usecase.admin;

import com.cems.server.common.SiteWallet;
import com.cems.server.common.UserStatus;
import com.cems.server.model.entity.UserEntity;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public final class UserSpecifications {

    private UserSpecifications() {
    }

    public static Specification<UserEntity> search(UserStatus status, String keyword) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            // The owner of the site wallet is not a real user, so it is never listed
            predicates.add(cb.notEqual(root.get("email"), SiteWallet.OWNER_EMAIL));

            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }

            if (keyword != null && !keyword.isBlank()) {
                String pattern = "%" + escapeLike(keyword) + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("name")), pattern, '\\'),
                        cb.like(cb.lower(root.get("email")), pattern, '\\')));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    // Prevents the user from injecting LIKE wildcards such as % or _
    private static String escapeLike(String value) {
        return value.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }
}