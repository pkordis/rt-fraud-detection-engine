package com.shaype.interview.fde.model.analysis.calculator;

import com.shaype.interview.fde.model.analysis.RiskScore;
import com.shaype.interview.fde.model.service.Transaction;
import com.shaype.interview.fde.util.DateUtilities;

import java.math.BigDecimal;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import static com.shaype.interview.fde.util.MathUtilities.percentageOf;
import static java.math.BigDecimal.ONE;

public class CardDrainingAttemptRiskCalculator extends RiskScoreCalculator<Transaction> {
    private final Date oneHourAgo = DateUtilities.fromNowUtc(-2, ChronoUnit.HOURS);

    public CardDrainingAttemptRiskCalculator(final List<Transaction> allTransactions) {
        super(allTransactions);
    }

    @Override
    public RiskScore calculateRiskScore(final Transaction transactionUnderAnalysis) {
        Optional<RiskScore> riskScore;

        // Step 1: If the transaction is of a large amount, find the history of large transactions (66% of the
        //         transaction-time's limit on the card). If there's none then move to Step 2, otherwise make the risk
        //         relative to the number of occurrences.
        riskScore = historicalLargeTransactionsBias(transactionUnderAnalysis);
        if (riskScore.isPresent()) {
            return riskScore.get();
        }

        // Step 2: Collect the amounts of the transactions which occurred in the last 1h, from a reasonable number of
        //         latest samples. If there are one or more transactions, get their amounts sum and if large, make it
        //         relative to the amount charged.
        riskScore = lastHourAmountsSumBias(transactionUnderAnalysis);
        if (riskScore.isPresent()) {
            return riskScore.get();
        }

        // Step 3: In any other case, make the risk proportional to the amount of the transaction under analysis,
        //         compared to the card's limit.
        return wrap(
            percentageOf(transactionUnderAnalysis.getAmount(), transactionUnderAnalysis.getCard().getLimit()),
            "calculateRiskScore_terminal"
        );
    }

    Optional<RiskScore> historicalLargeTransactionsBias(final Transaction transactionUnderAnalysis) {
        if (isLarge(transactionUnderAnalysis)) {
            final long largeTransactionsCount = allTransactions
                .stream()
                .filter(this::isLarge)
                .count();
            if (largeTransactionsCount > 0) {
                // E.g. if there are 2 large historical transactions L(t) in range, and we get a 3rd one L(a), the risk is
                // going to be 1 / 2L(t) + L(a) * 100 = 33%
                return Optional.of(wrap(
                    percentageOf(ONE, new BigDecimal(largeTransactionsCount + 1)),
                    "historicalLargeTransactionsBias"
                ));
            }
        }
        return Optional.empty();
    }

    Optional<RiskScore> lastHourAmountsSumBias(final Transaction transactionUnderAnalysis) {
        final List<BigDecimal> lastTwoHourAmounts = allTransactions
            .subList(allTransactions.size() - MIN_DATA_UNITS_REQUIRED, allTransactions.size())
            .stream()
            .filter(t -> t.getDate().after(oneHourAgo))
            .map(Transaction::getAmount)
            .toList();
        if (!lastTwoHourAmounts.isEmpty()) {
            final BigDecimal sum = lastTwoHourAmounts
                .stream()
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            if (isLarge(sum, transactionUnderAnalysis.getCard().getLimit())) {
                return Optional.of(wrap(
                    percentageOf(sum, transactionUnderAnalysis.getCard().getLimit()),
                    "lastHourAmountsSumBias"
                ));
            }
        }
        return Optional.empty();
    }

    boolean isLarge(final Transaction t) {
        return isLarge(t.getAmount(), t.getCard().getLimit());
    }

    boolean isLarge(final BigDecimal amount, final BigDecimal creditLimit) {
        return percentageOf(amount, creditLimit) >= 66;
    }
}
