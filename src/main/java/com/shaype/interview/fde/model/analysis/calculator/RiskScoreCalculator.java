package com.shaype.interview.fde.model.analysis.calculator;

import com.shaype.interview.fde.model.analysis.DataUnitTrainable;
import com.shaype.interview.fde.model.analysis.RiskScore;

import java.util.List;

public abstract class RiskScoreCalculator<D> implements DataUnitTrainable<D> {
    public static final String VERSION = "0.1.0"; // TODO: Find a way to align it with the deliverable's versioning

    protected final List<D> allTransactions;

    protected RiskScoreCalculator(final List<D> allDataUnits) {
        this.allTransactions = allDataUnits;
    }

    public abstract RiskScore calculateRiskScore(final D dataUnitUnderAnalysis);

    /**
     * Convenience method for constructing a {@link RiskScore} instance.
     *
     * TODO: Find a way to remove the need of the bias passing and instead use the enclosing method name + line on this
     *       method's call found in the callstack. Investigate the performance of this in runtime
     **/
    public final RiskScore wrap(
        final int score,
        final String bias
    ) {
        return RiskScore
            .builder()
            .score(score)
            .calculationModel(RiskScore.CalculationModel
                .builder()
                .name(getClass().getSimpleName() + ":" + bias)
                .version(VERSION)
                .build()
            )
            .build();
    }
}
