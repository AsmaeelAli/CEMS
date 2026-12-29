package com.cems.server.model.dto;

import com.cems.server.common.TransferDirection;

// The same transfer is OUT for its sender and IN for its receiver
public record AccountTransferDto(
        TransferDirection direction,
        TransferSummaryDto transfer
) {
}
