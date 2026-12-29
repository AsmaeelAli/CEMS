package com.cems.server.usecase.account;

import com.cems.server.common.Normalizer;
import com.cems.server.common.UserStatus;
import com.cems.server.exception.BusinessRuleException;
import com.cems.server.exception.ConflictException;
import com.cems.server.model.dto.TransferReceiptDto;
import com.cems.server.model.entity.AccountEntity;
import com.cems.server.model.entity.TransferEntity;
import com.cems.server.repository.AccountRepository;
import com.cems.server.repository.TransferRepo;
import com.cems.server.repository.UserRepo;
import com.cems.server.security.AuthenticatedUser;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.NoSuchElementException;
import java.util.UUID;

@Service
public class AccountTransferService {

    private final AccountRepository accountRepository;
    private final TransferRepo transferRepo;
    private final UserRepo userRepo;
    private final Normalizer normalizer;
    private final TransferMapper transferMapper;
    private final ApplicationEventPublisher applicationEventPublisher;
    private final TransferFeeCalculator transferFeeCalculator;
    private final SiteWalletFinder siteWalletFinder;

    public AccountTransferService(AccountRepository accountRepository, TransferRepo transferRepo,
                                  Normalizer normalizer, TransferMapper transferMapper, UserRepo userRepo,
                                  ApplicationEventPublisher applicationEventPublisher,
                                  TransferFeeCalculator transferFeeCalculator,
                                  SiteWalletFinder siteWalletFinder) {

        this.userRepo = userRepo;
        this.accountRepository = accountRepository;
        this.transferRepo = transferRepo;
        this.normalizer = normalizer;
        this.transferMapper = transferMapper;
        this.applicationEventPublisher = applicationEventPublisher;
        this.transferFeeCalculator = transferFeeCalculator;
        this.siteWalletFinder = siteWalletFinder;
    }

    @Transactional
    public TransferReceiptDto execute(String receiverAlias, BigDecimal amount) {
        // Checks that need no database
        if (amount == null || amount.signum() <= 0) {
            throw new BusinessRuleException("Transfer amount must be greater than zero");
        }

        AuthenticatedUser user = (AuthenticatedUser) SecurityContextHolder
                .getContext().getAuthentication().getPrincipal();
        String normalizedAlias = normalizer.normalize(receiverAlias);

        // Resolve ids only (no account is loaded before the locks are taken)
        UUID senderId = accountRepository.findIdByUserId(user.id())
                .orElseThrow(() -> new NoSuchElementException("You do not own an account"));
        UUID receiverId = accountRepository.findIdByAlias(normalizedAlias)
                .orElseThrow(() -> new NoSuchElementException("Recipient account not found"));
        UUID siteWalletId = siteWalletFinder.findAccountId();

        if (senderId.equals(receiverId)) {
            throw new BusinessRuleException("You cannot transfer to your own account");
        }

        // Lock both accounts in a deterministic order, whatever the transfer direction
        UUID firstId = senderId.compareTo(receiverId) < 0 ? senderId : receiverId;
        UUID secondId = firstId.equals(senderId) ? receiverId : senderId;
        AccountEntity first = lock(firstId);
        AccountEntity second = lock(secondId);

        AccountEntity sender = first.getId().equals(senderId) ? first : second;
        AccountEntity receiver = sender == first ? second : first;

        // The alias may have changed between the lookup and the lock
        if (!normalizedAlias.equals(receiver.getAlias())) {
            throw new ConflictException("Recipient alias has changed, please try again");
        }
        // A recipient whose user is not active cannot receive money
        if (!userRepo.existsByIdAndStatus(receiver.getUserId(), UserStatus.ACTIVE)) {
            throw new BusinessRuleException("Recipient account cannot receive transfers");
        }
        if (!sender.getCurrency().equals(receiver.getCurrency())) {
            throw new BusinessRuleException("Accounts use different currencies");
        }

        // The sender pays the fee on top, and the receiver gets the full amount.
        // Sufficient funds for both are checked inside debit()
        BigDecimal fee = transferFeeCalculator.feeFor(amount);
        sender.debit(amount.add(fee));
        receiver.credit(amount);

        // Every transfer needs this same row. Locking it last keeps the wait short,
        // and always after the two accounts, so transfers cannot deadlock.
        lock(siteWalletId).credit(fee);

        TransferEntity transfer = transferRepo.save(new TransferEntity(
                sender.getId(), receiver.getId(), amount, fee, sender.getCurrency(),
                sender.getAlias(), receiver.getAlias()));

        // Delivered after the commit, so both screens read the new balances
        applicationEventPublisher.publishEvent(
                new MoneyTransferredEvent(sender.getUserId(), receiver.getUserId()));

        return transferMapper.toDto(transfer);
    }

    private AccountEntity lock(UUID id) {
        return accountRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new NoSuchElementException("Account not found"));
    }
}
