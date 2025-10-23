package com.shaype.interview.fde.model.analysis.calculator;

import com.shaype.interview.fde.model.analysis.RiskScore;
import com.shaype.interview.fde.model.service.CardDetails;
import com.shaype.interview.fde.model.service.Transaction;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static com.shaype.interview.fde.model.analysis.TestUtilities.newTransaction;
import static com.shaype.interview.fde.util.DateUtilities.fromNowUtc;
import static java.time.temporal.ChronoUnit.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assumptions.assumingThat;

class CardDrainingAttemptRiskCalculatorTest {
    @Test
    @DisplayName("Should calculate a low risk score based on previous large transactions")
    void shouldCalculateLowRiskScoreBasedOnPreviousLargeTransactions() {
        // Prepare
        final CardDetails card = CardDetails
            .builder()
            .limit(new BigDecimal("5000.00"))
            .type(CardDetails.Type.CREDIT)
            .build();
        final List<Transaction> transactionsStack = List.of(
            newTransaction(card, "4500.12", fromNowUtc(-2, MONTHS)),
            newTransaction(card, "50.00", fromNowUtc(-3, WEEKS)),
            newTransaction(card, "23.76", fromNowUtc(-2, WEEKS)),
            newTransaction(card, "7.00", fromNowUtc(-12, DAYS)),
            newTransaction(card, "3850.00", fromNowUtc(-6, DAYS)),
            newTransaction(card, "45.50", fromNowUtc(-2, DAYS)),
            newTransaction(card, "8.90", fromNowUtc(-1, DAYS))
        );
        final Transaction transactionUnderAnalysis = newTransaction(card, "4100.00", fromNowUtc(100, MILLIS));
        final CardDrainingAttemptRiskCalculator model = new CardDrainingAttemptRiskCalculator(transactionsStack);

        // Execute
        final Optional<RiskScore> riskScoreOptional = model.historicalLargeTransactionsBias(transactionUnderAnalysis);

        // Verify
        assertThat(riskScoreOptional)
            .isPresent()
            .hasValueSatisfying(riskScore -> {
                assertThat(riskScore.getScore()).isLessThan(40);
                assertThat(riskScore.getCalculationModel().getName())
                    .isEqualTo("CardDrainingAttemptRiskCalculator:historicalLargeTransactionsBias");
                assertThat(riskScore.getCalculationModel().getVersion())
                    .isEqualTo(CardDrainingAttemptRiskCalculator.VERSION);
            });
    }

    @Test
    @DisplayName("""
        Should calculate a high risk score based on a surge of high amount transactions within the last hour, summing
        up to an amount close to the card's limit"""
    )
    void shouldCalculateHighRiskScoreBasedOnHigherAmountTransactionsWithinLastHour() {
        // Prepare
        final CardDetails card = CardDetails
            .builder()
            .limit(new BigDecimal("3000.00"))
            .type(CardDetails.Type.CREDIT)
            .build();
        final List<Transaction> transactionsStack = List.of(
            newTransaction(card, "4500.12", fromNowUtc(-2, MONTHS)),
            newTransaction(card, "50.00", fromNowUtc(-3, WEEKS)),
            newTransaction(card, "23.76", fromNowUtc(-2, WEEKS)),
            newTransaction(card, "7.00", fromNowUtc(-12, DAYS)),
            newTransaction(card, "3850.00", fromNowUtc(-6, DAYS)),
            newTransaction(card, "45.50", fromNowUtc(-2, DAYS)),
            newTransaction(card, "8.90", fromNowUtc(-1, DAYS)),
            newTransaction(card, "300.00", fromNowUtc(-50, MINUTES)),
            newTransaction(card, "450.00", fromNowUtc(-40, MINUTES)),
            newTransaction(card, "200.00", fromNowUtc(-38, MINUTES)),
            newTransaction(card, "500.00", fromNowUtc(-35, MINUTES)),
            newTransaction(card, "1000.00", fromNowUtc(-30, MINUTES)),
            newTransaction(card, "400.00", fromNowUtc(-15, MINUTES)),
            newTransaction(card, "10.00", fromNowUtc(-7, MINUTES))
        );
        final Transaction transactionUnderAnalysis = newTransaction(card, "800.00", fromNowUtc(100, MILLIS));
        final CardDrainingAttemptRiskCalculator model = new CardDrainingAttemptRiskCalculator(transactionsStack);

        // Execute
        final Optional<RiskScore> riskScoreOptional = model.lastHourAmountsSumBias(transactionUnderAnalysis);

        // Verify
        assertThat(riskScoreOptional)
            .isPresent()
            .hasValueSatisfying(riskScore -> {
                assertThat(riskScore.getScore())
                    .isEqualTo(95);
                assertThat(riskScore.getCalculationModel().getName())
                    .isEqualTo("CardDrainingAttemptRiskCalculator:lastHourAmountsSumBias");
                assertThat(riskScore.getCalculationModel().getVersion())
                    .isEqualTo(CardDrainingAttemptRiskCalculator.VERSION);
            });
    }

    @Test
    @DisplayName("""
        Should rule out a possible risk score based on a surge of high amount transactions within the last hour, summing
        up to an amount not close to the card's limit"""
    )
    void shouldRuleOutPossibleRiskScoreBasedOnHigherAmountTransactionsWithinLastHour() {
        // Prepare
        final CardDetails card = CardDetails
            .builder()
            .limit(new BigDecimal("3000.00"))
            .type(CardDetails.Type.CREDIT)
            .build();
        final List<Transaction> transactionsStack = List.of(
            newTransaction(card, "4500.12", fromNowUtc(-2, MONTHS)),
            newTransaction(card, "50.00", fromNowUtc(-3, WEEKS)),
            newTransaction(card, "23.76", fromNowUtc(-2, WEEKS)),
            newTransaction(card, "7.00", fromNowUtc(-12, DAYS)),
            newTransaction(card, "3850.00", fromNowUtc(-6, DAYS)),
            newTransaction(card, "45.50", fromNowUtc(-2, DAYS)),
            newTransaction(card, "8.90", fromNowUtc(-1, DAYS)),
            newTransaction(card, "50.00", fromNowUtc(-50, MINUTES)),
            newTransaction(card, "60.00", fromNowUtc(-40, MINUTES)),
            newTransaction(card, "20.00", fromNowUtc(-38, MINUTES)),
            newTransaction(card, "50.00", fromNowUtc(-35, MINUTES)),
            newTransaction(card, "100.00", fromNowUtc(-30, MINUTES)),
            newTransaction(card, "40.00", fromNowUtc(-15, MINUTES)),
            newTransaction(card, "8.46", fromNowUtc(-7, MINUTES))
        );
        final Transaction transactionUnderAnalysis = newTransaction(card, "800.00", fromNowUtc(100, MILLIS));
        final CardDrainingAttemptRiskCalculator model = new CardDrainingAttemptRiskCalculator(transactionsStack);

        // Execute
        final Optional<RiskScore> riskScoreOptional = model.lastHourAmountsSumBias(transactionUnderAnalysis);

        // Verify
        assertThat(riskScoreOptional).isEmpty();
    }

    @ParameterizedTest
    @ValueSource(ints = {5, 50, 100, 400, 800, 2000, 2500})
    @DisplayName("""
        Should calculate a risk score proportional to the amount of the transaction under analysis, compared to the
        card's limit"""
    )
    void shouldCalculateRiskScoreProportionalToTheAmountOfTransactionUnderAnalysisAndCardLimit(final int i) {
        // Prepare
        final CardDetails card = CardDetails
            .builder()
            .limit(new BigDecimal("3000.00"))
            .type(CardDetails.Type.CREDIT)
            .build();
        final List<Transaction> transactionsStack = List.of(
            newTransaction(card, "37.12", fromNowUtc(-2, MONTHS)),
            newTransaction(card, "50.00", fromNowUtc(-3, WEEKS)),
            newTransaction(card, "23.76", fromNowUtc(-2, WEEKS)),
            newTransaction(card, "7.00", fromNowUtc(-12, DAYS)),
            newTransaction(card, "80.00", fromNowUtc(-6, DAYS)),
            newTransaction(card, "45.50", fromNowUtc(-2, DAYS)),
            newTransaction(card, "8.90", fromNowUtc(-1, DAYS)),
            newTransaction(card, "50.00", fromNowUtc(-50, MINUTES)),
            newTransaction(card, "60.00", fromNowUtc(-40, MINUTES)),
            newTransaction(card, "20.00", fromNowUtc(-38, MINUTES)),
            newTransaction(card, "50.00", fromNowUtc(-35, MINUTES)),
            newTransaction(card, "100.00", fromNowUtc(-30, MINUTES)),
            newTransaction(card, "40.00", fromNowUtc(-15, MINUTES)),
            newTransaction(card, "8.46", fromNowUtc(-7, MINUTES))
        );
        final Transaction transactionUnderAnalysis = newTransaction(card, String.valueOf(i), fromNowUtc(100, MILLIS));
        final CardDrainingAttemptRiskCalculator model = new CardDrainingAttemptRiskCalculator(transactionsStack);

        // Execute
        final RiskScore riskScore = model.calculateRiskScore(transactionUnderAnalysis);

        // Verify
        assumingThat(i < 2000, () -> assertThat(riskScore.getScore()).isLessThan(66));
        assumingThat(i >= 2000, () -> assertThat(riskScore.getScore()).isGreaterThanOrEqualTo(66));
        assertThat(riskScore.getCalculationModel().getName())
            .isEqualTo("CardDrainingAttemptRiskCalculator:calculateRiskScore_terminal");
        assertThat(riskScore.getCalculationModel().getVersion())
            .isEqualTo(CardDrainingAttemptRiskCalculator.VERSION);
    }
}