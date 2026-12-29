package com.cems.server.test;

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
import com.cems.server.usecase.account.AccountTransferService;
import com.cems.server.usecase.account.MoneyTransferredEvent;
import com.cems.server.usecase.account.SiteWalletFinder;
import com.cems.server.usecase.account.TransferFeeCalculator;
import com.cems.server.usecase.account.TransferMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AccountTransferServiceTest {

    private static final UUID SENDER_USER_ID = UUID.fromString("aaaaaaaa-0000-0000-0000-000000000001");
    private static final UUID RECEIVER_USER_ID = UUID.fromString("bbbbbbbb-0000-0000-0000-000000000002");

    // LOW_ID is smaller than HIGH_ID, so it must always be locked first
    private static final UUID LOW_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private static final UUID HIGH_ID = UUID.fromString("00000000-0000-0000-0000-000000000002");

    // Smaller than both on purpose: it must be locked last, whatever its id is
    private static final UUID SITE_WALLET_ID = UUID.fromString("00000000-0000-0000-0000-000000000000");
    private static final UUID SITE_WALLET_USER_ID = UUID.fromString("cccccccc-0000-0000-0000-000000000003");

    @Mock
    private AccountRepository accountRepository;
    @Mock
    private TransferRepo transferRepo;
    @Mock
    private UserRepo userRepo;
    @Mock
    private ApplicationEventPublisher eventPublisher;
    @Mock
    private SiteWalletFinder siteWalletFinder;

    private AccountTransferService service;
    private AccountEntity sender;
    private AccountEntity receiver;
    private AccountEntity siteWallet;

    @BeforeEach
    void setUp() {
        service = new AccountTransferService(
                accountRepository, transferRepo, new Normalizer(), new TransferMapper(), userRepo,
                eventPublisher,
                new TransferFeeCalculator(new BigDecimal("0.01"), new BigDecimal("0.15")), siteWalletFinder);
        loginAs(SENDER_USER_ID);
        arrange(LOW_ID, HIGH_ID);
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    // ---------- Successful transfers ----------

    @Test
    void transfersMoneyAndReturnsReceipt() {
        TransferReceiptDto receipt = service.execute("  Bob123 ", new BigDecimal("30.00"));

        // The sender pays 30.00 plus the fee, and the receiver gets the full 30.00
        assertBalance("69.70", sender);
        assertBalance("80.00", receiver);
        assertBalance("0.30", siteWallet);

        assertEquals("sender1", receipt.fromAlias());
        assertEquals("bob123", receipt.toAlias());
        assertMoney("30.00", receipt.amount());
        assertMoney("0.30", receipt.fee());
        assertEquals("JOD", receipt.currency());
        assertNotNull(receipt.createdAt());

        // The alias must be normalized before the lookup
        verify(accountRepository).findIdByAlias("bob123");
    }

    @Test
    void savesARecordOfTheTransfer() {
        service.execute("bob123", new BigDecimal("30.00"));

        TransferEntity saved = captureSavedTransfer();
        assertEquals(LOW_ID, saved.getFromAccountId());
        assertEquals(HIGH_ID, saved.getToAccountId());
        assertMoney("30.00", saved.getAmount());
        assertMoney("0.30", saved.getFee());
        assertEquals("JOD", saved.getCurrency());
        assertEquals("sender1", saved.getFromAlias());
        assertEquals("bob123", saved.getToAlias());
    }

    @Test
    void announcesTheTransferToBothUsers() {
        service.execute("bob123", new BigDecimal("30.00"));

        verify(eventPublisher).publishEvent(new MoneyTransferredEvent(SENDER_USER_ID, RECEIVER_USER_ID));
    }

    @Test
    void allowsATransferThatUsesTheWholeBalance() {
        ReflectionTestUtils.setField(sender, "balance", new BigDecimal("101.00"));

        service.execute("bob123", new BigDecimal("100.00"));

        assertBalance("0.00", sender);
        assertBalance("150.00", receiver);
    }

    @Test
    void keepsExactDecimalPrecision() {
        ReflectionTestUtils.setField(sender, "balance", new BigDecimal("0.30"));
        ReflectionTestUtils.setField(receiver, "balance", new BigDecimal("0.20"));

        service.execute("bob123", new BigDecimal("0.10"));

        // 0.10 plus the minimum fee of 0.15
        assertBalance("0.05", sender);
        assertBalance("0.30", receiver);
        assertBalance("0.15", siteWallet);
    }

    @Test
    void allowsASenderWithoutAnAlias() {
        ReflectionTestUtils.setField(sender, "alias", null);

        service.execute("bob123", new BigDecimal("10.00"));

        assertNull(captureSavedTransfer().getFromAlias());
        assertBalance("89.85", sender);
    }

    // ---------- Lock order ----------

    @Test
    void locksLowerIdFirstWhenSenderHasTheLowerId() {
        service.execute("bob123", new BigDecimal("10.00"));

        verifyLockOrderThenSave();
        assertBalance("89.85", sender);
        assertBalance("60.00", receiver);
    }

    @Test
    void locksLowerIdFirstWhenSenderHasTheHigherId() {
        // Opposite direction: the sender now owns the higher id
        arrange(HIGH_ID, LOW_ID);

        service.execute("bob123", new BigDecimal("10.00"));

        verifyLockOrderThenSave();
        assertBalance("89.85", sender);
        assertBalance("60.00", receiver);
    }

    // ---------- Amount validation ----------

    @ParameterizedTest
    @ValueSource(strings = {"0", "0.00", "-0.01", "-100"})
    void rejectsZeroOrNegativeAmount(String amount) {
        BusinessRuleException ex = assertThrows(BusinessRuleException.class,
                () -> service.execute("bob123", new BigDecimal(amount)));

        assertEquals("Transfer amount must be greater than zero", ex.getMessage());
        verifyNoInteractions(accountRepository, transferRepo, userRepo);
    }

    @Test
    void rejectsNullAmount() {
        BusinessRuleException ex = assertThrows(BusinessRuleException.class,
                () -> service.execute("bob123", null));

        assertEquals("Transfer amount must be greater than zero", ex.getMessage());
        verifyNoInteractions(accountRepository, transferRepo, userRepo);
    }

    // ---------- Account resolution ----------

    @Test
    void failsWhenSenderHasNoAccount() {
        when(accountRepository.findIdByUserId(SENDER_USER_ID)).thenReturn(Optional.empty());

        NoSuchElementException ex = assertThrows(NoSuchElementException.class,
                () -> service.execute("bob123", new BigDecimal("10.00")));

        assertEquals("You do not own an account", ex.getMessage());
        verifyNoLockWasTaken();
        assertNothingChanged();
    }

    @Test
    void failsWhenReceiverAliasDoesNotExist() {
        when(accountRepository.findIdByAlias("bob123")).thenReturn(Optional.empty());

        NoSuchElementException ex = assertThrows(NoSuchElementException.class,
                () -> service.execute("bob123", new BigDecimal("10.00")));

        assertEquals("Recipient account not found", ex.getMessage());
        verifyNoLockWasTaken();
        assertNothingChanged();
    }

    @Test
    void rejectsTransferToTheSendersOwnAccount() {
        when(accountRepository.findIdByAlias("bob123")).thenReturn(Optional.of(sender.getId()));

        BusinessRuleException ex = assertThrows(BusinessRuleException.class,
                () -> service.execute("bob123", new BigDecimal("10.00")));

        assertEquals("You cannot transfer to your own account", ex.getMessage());
        verifyNoLockWasTaken();
        assertNothingChanged();
    }

    // ---------- Failures after the lookup ----------

    @Test
    void failsWhenTheFirstLockedAccountIsMissing() {
        when(accountRepository.findByIdForUpdate(LOW_ID)).thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class,
                () -> service.execute("bob123", new BigDecimal("10.00")));

        // The second lock must not even be attempted
        verify(accountRepository, never()).findByIdForUpdate(HIGH_ID);
        assertNothingChanged();
    }

    @Test
    void failsWhenTheSecondLockedAccountIsMissing() {
        when(accountRepository.findByIdForUpdate(HIGH_ID)).thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class,
                () -> service.execute("bob123", new BigDecimal("10.00")));

        assertNothingChanged();
    }

    @Test
    void failsWhenReceiverAliasChangedBeforeTheLock() {
        ReflectionTestUtils.setField(receiver, "alias", "renamed1");

        ConflictException ex = assertThrows(ConflictException.class,
                () -> service.execute("bob123", new BigDecimal("10.00")));

        assertEquals("Recipient alias has changed, please try again", ex.getMessage());
        assertNothingChanged();
    }

    @Test
    void rejectsReceiverWhoseUserIsNotActive() {
        when(userRepo.existsByIdAndStatus(RECEIVER_USER_ID, UserStatus.ACTIVE)).thenReturn(false);

        BusinessRuleException ex = assertThrows(BusinessRuleException.class,
                () -> service.execute("bob123", new BigDecimal("10.00")));

        assertEquals("Recipient account cannot receive transfers", ex.getMessage());
        assertNothingChanged();
    }

    @Test
    void rejectsDifferentCurrencies() {
        ReflectionTestUtils.setField(receiver, "currency", "USD");

        BusinessRuleException ex = assertThrows(BusinessRuleException.class,
                () -> service.execute("bob123", new BigDecimal("10.00")));

        assertEquals("Accounts use different currencies", ex.getMessage());
        assertNothingChanged();
    }

    @Test
    void rejectsInsufficientFundsWithoutChangingAnyBalance() {
        BusinessRuleException ex = assertThrows(BusinessRuleException.class,
                () -> service.execute("bob123", new BigDecimal("100.01")));

        assertEquals("Insufficient funds", ex.getMessage());
        assertNothingChanged();
    }

    @Test
    void rejectsABalanceThatCoversTheAmountButNotTheFee() {
        BusinessRuleException ex = assertThrows(BusinessRuleException.class,
                () -> service.execute("bob123", new BigDecimal("100.00")));

        assertEquals("Insufficient funds", ex.getMessage());
        assertNothingChanged();
    }

    // ---------- Helpers ----------

    // Builds both accounts and stubs the whole happy path (lenient: failing tests stop early)
    private void arrange(UUID senderAccountId, UUID receiverAccountId) {
        sender = account(senderAccountId, SENDER_USER_ID, "100.00", "sender1");
        receiver = account(receiverAccountId, RECEIVER_USER_ID, "50.00", "bob123");
        siteWallet = account(SITE_WALLET_ID, SITE_WALLET_USER_ID, "0.00", null);

        lenient().when(accountRepository.findIdByUserId(SENDER_USER_ID)).thenReturn(Optional.of(senderAccountId));
        lenient().when(accountRepository.findIdByAlias("bob123")).thenReturn(Optional.of(receiverAccountId));
        lenient().when(accountRepository.findByIdForUpdate(senderAccountId)).thenReturn(Optional.of(sender));
        lenient().when(accountRepository.findByIdForUpdate(receiverAccountId)).thenReturn(Optional.of(receiver));
        lenient().when(siteWalletFinder.findAccountId()).thenReturn(SITE_WALLET_ID);
        lenient().when(accountRepository.findByIdForUpdate(SITE_WALLET_ID)).thenReturn(Optional.of(siteWallet));
        lenient().when(userRepo.existsByIdAndStatus(RECEIVER_USER_ID, UserStatus.ACTIVE)).thenReturn(true);
        lenient().when(transferRepo.save(any(TransferEntity.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    private AccountEntity account(UUID id, UUID userId, String balance, String alias) {
        AccountEntity account = new AccountEntity(
                userId, new BigDecimal(balance), alias, LocalDateTime.now(), LocalDateTime.now());
        // The id is generated by the database, so tests set it directly
        ReflectionTestUtils.setField(account, "id", id);
        return account;
    }

    private void loginAs(UUID userId) {
        AuthenticatedUser principal = new AuthenticatedUser(userId, "sender@example.com", "USER");
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities()));
    }

    private TransferEntity captureSavedTransfer() {
        ArgumentCaptor<TransferEntity> captor = ArgumentCaptor.forClass(TransferEntity.class);
        verify(transferRepo).save(captor.capture());
        return captor.getValue();
    }

    private void verifyLockOrderThenSave() {
        // Both accounts are locked, lower id first, then the site wallet, before anything is saved
        InOrder order = inOrder(accountRepository, transferRepo);
        order.verify(accountRepository).findByIdForUpdate(LOW_ID);
        order.verify(accountRepository).findByIdForUpdate(HIGH_ID);
        order.verify(accountRepository).findByIdForUpdate(SITE_WALLET_ID);
        order.verify(transferRepo).save(any(TransferEntity.class));
    }

    private void verifyNoLockWasTaken() {
        verify(accountRepository, never()).findByIdForUpdate(any(UUID.class));
    }

    private void assertNothingChanged() {
        verify(transferRepo, never()).save(any(TransferEntity.class));
        verifyNoInteractions(eventPublisher);
        assertBalance("100.00", sender);
        assertBalance("50.00", receiver);
        assertBalance("0.00", siteWallet);
    }

    private static void assertBalance(String expected, AccountEntity account) {
        assertMoney(expected, account.getBalance());
    }

    private static void assertMoney(String expected, BigDecimal actual) {
        // compareTo ignores scale, so 70.0 and 70.00 are equal here
        assertEquals(0, new BigDecimal(expected).compareTo(actual),
                "Expected " + expected + " but was " + actual);
    }
}
