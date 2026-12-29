package com.cems.server.usecase.account;

import com.cems.server.exception.BusinessRuleException;
import com.cems.server.model.dto.TransferFeeDto;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class GetTransferFeeService {

    private final TransferFeeCalculator transferFeeCalculator;

    public GetTransferFeeService(TransferFeeCalculator transferFeeCalculator) {
        this.transferFeeCalculator = transferFeeCalculator;
    }

    public TransferFeeDto execute(BigDecimal amount) {
        if (amount.signum() <= 0) {
            throw new BusinessRuleException("Transfer amount must be greater than zero");
        }
        BigDecimal fee = transferFeeCalculator.feeFor(amount);
        return new TransferFeeDto(amount, fee, amount.add(fee));
    }
}
