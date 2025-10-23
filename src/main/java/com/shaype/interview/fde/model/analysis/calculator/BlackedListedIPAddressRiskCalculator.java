package com.shaype.interview.fde.model.analysis.calculator;

import com.shaype.interview.fde.model.analysis.RiskScore;
import com.shaype.interview.fde.model.service.Transaction;

import java.util.List;

/**
 * Don't use - needs work
 */
public class BlackedListedIPAddressRiskCalculator extends RiskScoreCalculator<Transaction> {
    protected BlackedListedIPAddressRiskCalculator(final List<Transaction> allDataUnits) {
        super(allDataUnits);
    }

    @Override
    public RiskScore calculateRiskScore(final Transaction dataUnitUnderAnalysis) {
        // TODO: Tweak transaction to have IP address if isOnline == true.
        throw new UnsupportedOperationException("Not supported yet.");
    }
}
