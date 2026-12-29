package com.cems.server.usecase.account;

import com.cems.server.common.TransferDirection;
import com.cems.server.model.dto.AccountTransferDto;
import com.cems.server.model.dto.PageResponse;
import com.cems.server.model.entity.TransferEntity;
import com.cems.server.repository.AccountRepository;
import com.cems.server.repository.TransferRepo;
import com.cems.server.security.AuthenticatedUser;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.NoSuchElementException;
import java.util.UUID;

@Service
public class ListAccountTransfersService {

    // Newest first; the id tie-breaker keeps page order stable when transfers share the same time
    private static final Sort NEWEST_FIRST =
            Sort.by(Sort.Direction.DESC, "createdAt").and(Sort.by(Sort.Direction.ASC, "id"));

    private final AccountRepository accountRepository;
    private final TransferRepo transferRepo;
    private final TransferSummaryMapper transferSummaryMapper;

    public ListAccountTransfersService(AccountRepository accountRepository,
                                       TransferRepo transferRepo,
                                       TransferSummaryMapper transferSummaryMapper) {
        this.accountRepository = accountRepository;
        this.transferRepo = transferRepo;
        this.transferSummaryMapper = transferSummaryMapper;
    }

    @Transactional(readOnly = true)
    public PageResponse<AccountTransferDto> execute(int page, int size, TransferDirection direction) {
        // The account comes from the token, so a user can only ever list their own transfers
        AuthenticatedUser user = (AuthenticatedUser) SecurityContextHolder
                .getContext().getAuthentication().getPrincipal();
        UUID accountId = accountRepository.findIdByUserId(user.id())
                .orElseThrow(() -> new NoSuchElementException("You do not own an account"));

        Page<TransferEntity> transfers = transferRepo.findAll(
                AccountTransferSpecifications.ofAccount(accountId, direction),
                PageRequest.of(page, size, NEWEST_FIRST));
        Map<UUID, String> ownerNames = transferSummaryMapper.findOwnerNames(transfers);

        return PageResponse.from(transfers.map(transfer -> new AccountTransferDto(
                directionFor(accountId, transfer),
                transferSummaryMapper.toDto(transfer, ownerNames))));
    }

    private TransferDirection directionFor(UUID accountId, TransferEntity transfer) {
        return transfer.getFromAccountId().equals(accountId) ? TransferDirection.OUT : TransferDirection.IN;
    }
}
