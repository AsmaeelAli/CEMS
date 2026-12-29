package com.cems.server.usecase.account;

import java.util.UUID;

public record MoneyTransferredEvent(UUID senderUserId, UUID receiverUserId) {
}
