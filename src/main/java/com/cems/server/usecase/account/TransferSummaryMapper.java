package com.cems.server.usecase.account;

import com.cems.server.model.dto.TransferSummaryDto;
import com.cems.server.model.entity.AccountEntity;
import com.cems.server.model.entity.TransferEntity;
import com.cems.server.model.entity.UserEntity;
import com.cems.server.repository.AccountRepository;
import com.cems.server.repository.UserRepo;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

// Used by the admin's list and by the user's own list
@Component
public class TransferSummaryMapper {

    private final AccountRepository accountRepository;
    private final UserRepo userRepo;

    public TransferSummaryMapper(AccountRepository accountRepository, UserRepo userRepo) {
        this.accountRepository = accountRepository;
        this.userRepo = userRepo;
    }

    // Account id -> owner name. Two queries for the whole page, instead of queries for every row.
    public Map<UUID, String> findOwnerNames(Page<TransferEntity> transfers) {
        Set<UUID> accountIds = new HashSet<>();
        transfers.forEach(transfer -> {
            accountIds.add(transfer.getFromAccountId());
            accountIds.add(transfer.getToAccountId());
        });

        Map<UUID, UUID> userIdByAccountId = accountRepository.findAllById(accountIds).stream()
                .collect(Collectors.toMap(AccountEntity::getId, AccountEntity::getUserId));
        Map<UUID, String> nameByUserId = userRepo.findAllById(userIdByAccountId.values()).stream()
                .collect(Collectors.toMap(UserEntity::getId, UserEntity::getName));

        return userIdByAccountId.entrySet().stream()
                .collect(Collectors.toMap(Map.Entry::getKey, entry -> nameByUserId.get(entry.getValue())));
    }

    public TransferSummaryDto toDto(TransferEntity transfer, Map<UUID, String> ownerNames) {
        return new TransferSummaryDto(
                transfer.getId(),
                ownerNames.get(transfer.getFromAccountId()),
                transfer.getFromAlias(),
                ownerNames.get(transfer.getToAccountId()),
                transfer.getToAlias(),
                transfer.getAmount(),
                transfer.getFee(),
                transfer.getCurrency(),
                transfer.getCreatedAt());
    }
}
