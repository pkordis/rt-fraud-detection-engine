package com.shaype.interview.fde.model.analysis.calculator;

import com.shaype.interview.fde.model.analysis.RiskScore;
import com.shaype.interview.fde.model.service.Transaction;
import com.shaype.interview.fde.util.DateUtilities;

import java.math.BigDecimal;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.List;

public class TransactionBurstCalculator extends RiskScoreCalculator<Transaction> {
    private static final int OCCURRENCES_THRESHOLD = 5;

    private final Date twoMinutesAgo = DateUtilities.fromNowUtc(-2, ChronoUnit.MINUTES);

    public TransactionBurstCalculator(final List<Transaction> allTransactions) {
        super(allTransactions);
    }

    @Override
    public RiskScore calculateRiskScore(final Transaction transactionUnderAnalysis) {
        final List<BigDecimal> lastTwoMinutesAmounts = allTransactions
            .subList(allTransactions.size() - MIN_DATA_UNITS_REQUIRED, allTransactions.size())
            .stream()
            .filter(t -> t.getDate().after(twoMinutesAgo))
            .map(Transaction::getAmount)
            .toList();

        return wrap(
            lastTwoMinutesAmounts.size() >= OCCURRENCES_THRESHOLD ? 100 : 0,
            "calculateRiskScore_terminal"
        );
    }
}
