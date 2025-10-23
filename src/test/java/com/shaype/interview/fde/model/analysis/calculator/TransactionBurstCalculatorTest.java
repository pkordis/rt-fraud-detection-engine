package com.shaype.interview.fde.model.analysis.calculator;

import com.shaype.interview.fde.model.analysis.RiskScore;
import com.shaype.interview.fde.model.service.CardDetails;
import com.shaype.interview.fde.model.service.Transaction;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static com.shaype.interview.fde.model.analysis.TestUtilities.newTransaction;
import static com.shaype.interview.fde.util.DateUtilities.fromNowUtc;
import static java.time.temporal.ChronoUnit.*;
import static org.assertj.core.api.Assertions.assertThat;

class TransactionBurstCalculatorTest {
    @Test
    @DisplayName("Should calculate a high risk score based on a transaction burst detected in the last 2 minutes")
    void shouldCalculateHighRiskScoreBasedOnTransactionBurst() {
        // Prepare
        final CardDetails card = CardDetails
            .builder()
            .limit(new BigDecimal("3000.00"))
            .type(CardDetails.Type.DEBIT)
            .build();
        final List<Transaction> transactionsStack = List.of(
            newTransaction(card, "115.00", fromNowUtc(-6, DAYS)),
            newTransaction(card, "25.00", fromNowUtc(-5, DAYS)),
            newTransaction(card, "99.95", fromNowUtc(-3, DAYS)),
            newTransaction(card, "15.00", fromNowUtc(-125, MINUTES)),
            newTransaction(card, "22.50", fromNowUtc(-110, SECONDS)),
            newTransaction(card, "9.75", fromNowUtc(-100, SECONDS)),
            newTransaction(card, "18.20", fromNowUtc(-90, SECONDS)),
            newTransaction(card, "30.00", fromNowUtc(-70, SECONDS)),
            newTransaction(card, "29.12", fromNowUtc(-60, SECONDS)),
            newTransaction(card, "12.40", fromNowUtc(-10, SECONDS))
        );
        final Transaction transactionUnderAnalysis = newTransaction(card, "25.00", fromNowUtc(100, MILLIS));
        final TransactionBurstCalculator model = new TransactionBurstCalculator(transactionsStack);

        // Execute
        final RiskScore riskScore = model.calculateRiskScore(transactionUnderAnalysis);

        // Verify
        assertThat(riskScore.getScore()).isEqualTo(100);
        assertThat(riskScore.getCalculationModel().getName())
            .isEqualTo("TransactionBurstCalculator:calculateRiskScore_terminal");
        assertThat(riskScore.getCalculationModel().getVersion())
            .isEqualTo(TransactionBurstCalculator.VERSION);
    }

    @Test
    @DisplayName("Should calculate a low risk score when no transaction burst is detected in the last 2 minutes")
    void shouldCalculateLowRiskScoreWhenNoTransactionBurstDetected() {
        // Prepare
        final CardDetails card = CardDetails
            .builder()
            .limit(new BigDecimal("3000.00"))
            .type(CardDetails.Type.DEBIT)
            .build();
        final List<Transaction> transactionsStack = List.of(
            newTransaction(card, "115.00", fromNowUtc(-6, DAYS)),
            newTransaction(card, "25.00", fromNowUtc(-5, DAYS)),
            newTransaction(card, "99.95", fromNowUtc(-3, DAYS)),
            newTransaction(card, "15.00", fromNowUtc(-2, HOURS)),
            newTransaction(card, "22.50", fromNowUtc(-1, HOURS)),
            newTransaction(card, "9.75", fromNowUtc(-50, MINUTES)),
            newTransaction(card, "18.20", fromNowUtc(-40, MINUTES)),
            newTransaction(card, "30.00", fromNowUtc(-10, MINUTES)),
            newTransaction(card, "29.12", fromNowUtc(-120, SECONDS)),
            newTransaction(card, "12.40", fromNowUtc(-60, SECONDS))
        );
        final Transaction transactionUnderAnalysis = newTransaction(card, "25.00", fromNowUtc(100, MILLIS));
        final TransactionBurstCalculator model = new TransactionBurstCalculator(transactionsStack);

        // Execute
        final RiskScore riskScore = model.calculateRiskScore(transactionUnderAnalysis);

        // Verify
        assertThat(riskScore.getScore()).isEqualTo(0);
        assertThat(riskScore.getCalculationModel().getName())
            .isEqualTo("TransactionBurstCalculator:calculateRiskScore_terminal");
        assertThat(riskScore.getCalculationModel().getVersion())
            .isEqualTo(TransactionBurstCalculator.VERSION);
    }
}
