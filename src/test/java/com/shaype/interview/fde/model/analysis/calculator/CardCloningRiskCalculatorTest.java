package com.shaype.interview.fde.model.analysis.calculator;

import com.shaype.interview.fde.model.service.Location;
import com.shaype.interview.fde.model.service.PointOfSale;
import com.shaype.interview.fde.model.service.Transaction;
import com.shaype.interview.fde.service.GlobalPositioningSystemService;
import com.shaype.interview.fde.util.DateUtilities;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.List;

import static org.mockito.Mockito.*;

class CardCloningRiskCalculatorTest {
    private GlobalPositioningSystemService spiedGpsService;

    @BeforeEach
    void beforeEach() {
        spiedGpsService = spy(new GlobalPositioningSystemService());
        spiedGpsService.afterPropertiesSet();
        // we need to do that as the instance may be stuck to the 1st assignment from another test instance
        spiedGpsService = GlobalPositioningSystemService.getInstance();
    }

    @Test
    @DisplayName("Should properly call the GlobalPositioningSystem service")
    void shouldProperlyCallTheGlobalPositioningSystemService() {
        // Prepare
        final Location pointA = mock(Location.class);
        final Location pointB = mock(Location.class);
        final Date lastTransactionDate = new Date();
        final Date transactionUnderAnalysisDate = DateUtilities.fromNowUtc(1337, ChronoUnit.MILLIS);
        final Duration expectedDuration = Duration.ofMillis(
            transactionUnderAnalysisDate.getTime() - lastTransactionDate.getTime()
        );
        final Transaction lastTransaction = Transaction
            .builder()
            .date(lastTransactionDate)
            .pointOfSale(PointOfSale
                .builder()
                .location(pointA)
                .isOnline(false)
                .build()
            )
            .build();
        final Transaction transactionUnderAnalysis = Transaction
            .builder()
            .date(transactionUnderAnalysisDate)
            .pointOfSale(PointOfSale
                .builder()
                .location(pointB)
                .isOnline(false)
                .build()
            )
            .build();
        final CardCloningRiskCalculator cardCloningRiskCalculator = new CardCloningRiskCalculator(
            List.of(lastTransaction)
        );

        // Execute
        cardCloningRiskCalculator.calculateRiskScore(transactionUnderAnalysis);

        // Verify
        verify(spiedGpsService, times(1)).isDistanceCoveredProbableWithin(
            same(pointA),
            same(pointB),
            eq(expectedDuration)
        );
    }
}