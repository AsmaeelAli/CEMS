package com.cems.server.test;

import com.cems.server.usecase.account.TransferFeeCalculator;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TransferFeeCalculatorTest {

    // Fixed numbers, so changing application.properties never breaks the test
    private final TransferFeeCalculator calculator =
            new TransferFeeCalculator(new BigDecimal("0.01"), new BigDecimal("0.15"));

    @ParameterizedTest
    @CsvSource({
            "0.01, 0.15",    // the minimum
            "10.00, 0.15",
            "15.00, 0.15",   // 1% equals the minimum here
            "15.50, 0.16",   // 0.155 is rounded up
            "50.00, 0.50",
            "1234.56, 12.35"
    })
    void chargesOnePercentButNeverLessThanTheMinimum(BigDecimal amount, BigDecimal expectedFee) {
        assertEquals(expectedFee, calculator.feeFor(amount));
    }
}
