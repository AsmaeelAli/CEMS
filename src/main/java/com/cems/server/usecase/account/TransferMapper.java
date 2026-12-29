package com.cems.server.usecase.account;

import com.cems.server.model.dto.TransferReceiptDto;
import com.cems.server.model.entity.TransferEntity;
import org.springframework.stereotype.Component;

@Component
public class TransferMapper {

    public TransferReceiptDto toDto(TransferEntity transfer) {
        return new TransferReceiptDto(transfer.getId(), transfer.getFromAlias(), transfer.getToAlias(),
                transfer.getAmount(), transfer.getFee(), transfer.getCurrency(), transfer.getCreatedAt());
    }
}
