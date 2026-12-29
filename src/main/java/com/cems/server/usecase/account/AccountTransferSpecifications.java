package com.cems.server.usecase.account;

import com.cems.server.common.TransferDirection;
import com.cems.server.model.entity.TransferEntity;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.UUID;

public final class AccountTransferSpecifications {

    private AccountTransferSpecifications() {
    }

    // A null direction returns both
    public static Specification<TransferEntity> ofAccount(UUID accountId, TransferDirection direction) {
        return (root, query, cb) -> {
            Predicate sent = cb.equal(root.get("fromAccountId"), accountId);
            Predicate received = cb.equal(root.get("toAccountId"), accountId);

            if (direction == TransferDirection.OUT) {
                return sent;
            }
            if (direction == TransferDirection.IN) {
                return received;
            }
            return cb.or(sent, received);
        };
    }
}
