package com.cems.server.usecase.account;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

// The only place that knows the fee rule: a share of the amount, and never less than the minimum.
// Both numbers come from application.properties.
@Component
public class TransferFeeCalculator {

    private final BigDecimal rate;
    private final BigDecimal minimum;

    public TransferFeeCalculator(@Value("${app.transfer.fee-rate}") BigDecimal rate,
                                 @Value("${app.transfer.fee-minimum}") BigDecimal minimum) {
        // A typing mistake stops the startup here, instead of charging a wrong fee
        if (rate.signum() < 0 || rate.compareTo(BigDecimal.ONE) >= 0 || minimum.signum() < 0) {
            throw new IllegalArgumentException(
                    "app.transfer.fee-rate must be from 0 to less than 1, and app.transfer.fee-minimum cannot be negative");
        }
        this.rate = rate;
        this.minimum = minimum;
    }

    public BigDecimal feeFor(BigDecimal amount) {
        // Balances are stored with two decimal places, so the fee is rounded to the same
        return amount.multiply(rate).max(minimum).setScale(2, RoundingMode.HALF_UP);
    }
}
