package com.shaype.interview.fde.model.analysis.calculator;

import com.shaype.interview.fde.model.analysis.RiskScore;
import com.shaype.interview.fde.model.service.Transaction;
import com.shaype.interview.fde.service.GlobalPositioningSystemService;

import java.time.Duration;
import java.util.List;

public class CardCloningRiskCalculator extends RiskScoreCalculator<Transaction> {
    private final GlobalPositioningSystemService gpsService = GlobalPositioningSystemService.getInstance();

    private Transaction lastPhysicallyMadeTransaction = null;

    public CardCloningRiskCalculator(final List<Transaction> allTransactions) {
        super(allTransactions);
        for (int i = allTransactions.size() - 1; i >= 0; i--) {
            final Transaction thisTransaction = allTransactions.get(i);
            if (!thisTransaction.getPointOfSale().isOnline()) {
                lastPhysicallyMadeTransaction = thisTransaction;
                break;
            }
        }
    }

    /**
     * Calculates risk score based on whether the distance between the last 2 transactions (if physical) could have been
     * covered in the time elapsed between them. Such probability could rule our the card being cloned and physically
     * used elsewhere.
     *
     * @param transactionUnderAnalysis The transaction to analyze.
     * @return 0 if the distance could have been covered in time, 100 otherwise.
     */
    @Override
    public RiskScore calculateRiskScore(final Transaction transactionUnderAnalysis) {
        if (lastPhysicallyMadeTransaction == null || transactionUnderAnalysis.getPointOfSale().isOnline()) {
            return wrap(0, "calculateRiskScore_noTwoPhysicalTransactionsInScope");
        }
        final Duration duration = Duration.ofMillis(
            transactionUnderAnalysis.getDate().getTime() - lastPhysicallyMadeTransaction.getDate().getTime()
        );
        // TODO: if we were to throw an exception here if accuracy is not sufficient, we could return a low(er) risk
        //       score instead of a binary one. Other thing we could do is to factor in the accuracy levels into the
        //       risk score, or make them proportional to the probability returned.
        final boolean distanceCoveredProbableWithin = gpsService.isDistanceCoveredProbableWithin(
            lastPhysicallyMadeTransaction.getPointOfSale().getLocation(),
            transactionUnderAnalysis.getPointOfSale().getLocation(),
            duration
        );
        return wrap(
            distanceCoveredProbableWithin ? 0 : 100,
            "calculateRiskScore_distanceCoveredProbableWithin"
        );
    }
}
