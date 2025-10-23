package com.shaype.interview.fde.model.analysis;

import com.shaype.interview.fde.model.analysis.calculator.CardCloningRiskCalculator;
import com.shaype.interview.fde.model.analysis.calculator.CardDrainingAttemptRiskCalculator;
import com.shaype.interview.fde.model.analysis.calculator.RiskScoreCalculator;
import com.shaype.interview.fde.model.analysis.calculator.TransactionBurstCalculator;
import com.shaype.interview.fde.model.service.Transaction;
import lombok.Getter;
import lombok.experimental.Accessors;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static com.shaype.interview.fde.util.MathUtilities.percentageOf;
import static java.math.BigDecimal.ONE;

public class CardTransactionAnalysisModel extends RiskScoreCalculator<Transaction> {
    @Getter
    @Accessors(fluent = true)
    private final boolean isSufficientlyTrained;

    /**
     * Trains the model with the provided transactions stack in an unsupervised way. The idea is that each model is
     * bespoke to the card being analyzed.
     *
     * @param transactionsStack Ordered list of [0, n) transactions made with the same card. Element 0 is the leftmost
     *                          where the n is the right most one. Moving from left to right is moving forward in time
     *                          with the last element being the most recent one in history.
     */
    public CardTransactionAnalysisModel(final List<Transaction> transactionsStack) {
        super(transactionsStack);
        // TODO: Find a way to using at least 3 transactions if card not used frequently, based on time series analysis
        isSufficientlyTrained = transactionsStack.size() > MIN_DATA_UNITS_REQUIRED;
    }

    /**
     * Calculates the % risk score for the last transaction based on the trained model. Typically, risk scores above 66%
     * should raise concerns.
     *
     * @return An integer between 0 and 100 representing the risk score for the last transaction.
     */
    @Override
    public RiskScore calculateRiskScore(final Transaction transactionUnderAnalysis) {
        final Map<RiskScoreCalculator<Transaction>, Float> riskCalculatorMap = Map.of(
            new CardDrainingAttemptRiskCalculator(allTransactions), 1.1F,
            new TransactionBurstCalculator(allTransactions), 1.0F,
            new CardCloningRiskCalculator(allTransactions), 0.8F
            // add more dragons here
        );
        return riskCalculatorMap
            .entrySet()
            .stream()
            .map(e -> {
                final RiskScore riskScore = e.getKey().calculateRiskScore(transactionUnderAnalysis);
                return RiskScore
                    .builder()
                    .score(Math.round(riskScore.getScore() * e.getValue()))
                    .calculationModel(riskScore.getCalculationModel())
                    .build();
            })
            .max(RiskScore::compareTo)
            .orElseThrow();
    }
}
