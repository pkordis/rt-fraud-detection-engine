package com.shaype.interview.fde.model.analysis;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class RiskScore implements Comparable<RiskScore> {
    private final int score;
    private final CalculationModel calculationModel;

    @Override
    public int compareTo(final RiskScore o) {
        return Integer.compare(getScore(), o.getScore());
    }

    @Data
    @Builder
    public static class CalculationModel {
        private final String name;
        private final String version;

        // TODO: instantiate once per class and reuse in a map in the calculator's class
        // As is, millions of transactions could pollute the string pool with these new strings
        @Override
        public String toString() {
            return name + "_v" + version;
        }
    }
}
