package com.cems.server.listener;

import com.cems.server.usecase.account.AccountStreamRegistry;
import com.cems.server.usecase.account.MoneyTransferredEvent;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class NotifyBalanceOnMoneyTransferredListener {

    private final AccountStreamRegistry accountStreamRegistry;

    public NotifyBalanceOnMoneyTransferredListener(AccountStreamRegistry accountStreamRegistry) {
        this.accountStreamRegistry = accountStreamRegistry;
    }

    // After the commit only: a rolled back transfer must not reach any screen
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handle(MoneyTransferredEvent event) {
        accountStreamRegistry.notifyChanged(event.senderUserId());
        accountStreamRegistry.notifyChanged(event.receiverUserId());
    }
}
