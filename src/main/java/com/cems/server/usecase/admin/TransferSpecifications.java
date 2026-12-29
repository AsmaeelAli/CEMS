package com.cems.server.usecase.admin;

import com.cems.server.model.entity.AccountEntity;
import com.cems.server.model.entity.TransferEntity;
import com.cems.server.model.entity.UserEntity;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class TransferSpecifications {

    private TransferSpecifications() {
    }

    // Both dates are inclusive, and a null filter is skipped
    public static Specification<TransferEntity> search(String keyword, LocalDate from, LocalDate to) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (from != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("createdAt"), from.atStartOfDay()));
            }

            // Before the start of the next day, so the whole last day is included
            if (to != null) {
                predicates.add(cb.lessThan(root.get("createdAt"), to.plusDays(1).atStartOfDay()));
            }

            if (keyword != null && !keyword.isBlank()) {
                String pattern = "%" + escapeLike(keyword) + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("fromAlias")), pattern, '\\'),
                        cb.like(cb.lower(root.get("toAlias")), pattern, '\\'),
                        root.get("fromAccountId").in(accountsOfUsersNamed(pattern, query, cb)),
                        root.get("toAccountId").in(accountsOfUsersNamed(pattern, query, cb))));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    // A transfer stores account ids only, so a user name is matched through the account
    private static Subquery<UUID> accountsOfUsersNamed(String pattern, CriteriaQuery<?> query, CriteriaBuilder cb) {
        Subquery<UUID> accountIds = query.subquery(UUID.class);
        Root<AccountEntity> account = accountIds.from(AccountEntity.class);
        Root<UserEntity> user = accountIds.from(UserEntity.class);

        return accountIds.select(account.get("id")).where(
                cb.equal(account.get("userId"), user.get("id")),
                cb.like(cb.lower(user.get("name")), pattern, '\\'));
    }

    // Prevents the admin from injecting LIKE wildcards such as % or _
    private static String escapeLike(String value) {
        return value.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }
}
