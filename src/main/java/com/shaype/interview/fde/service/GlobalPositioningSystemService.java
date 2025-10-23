package com.shaype.interview.fde.service;

import com.shaype.interview.fde.model.service.Location;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Scope("singleton")
@Service
public class GlobalPositioningSystemService implements InitializingBean {
    private static GlobalPositioningSystemService INSTANCE;

    /**
     * Not implemented - currently returning true for all inputs.
     * TODO: integrate with a real-world service to determine if the distance between two locations could be covered
     * in the given duration. This method should validate the {@link Location.AccuracyLevel} of each location is at
     * least equal to {@link Location.AccuracyLevel#CITY} before performing any calculations. If not, consider either a
     * bespoke exception thrown or returning false. If the duration of trip on the recommended means of transfer between
     * points is less than or equal to the provided duration, return true. Otherwise, return false.
     * Consider also to refactor the method to return a probability score (0.0 - 1.0) instead of a boolean.
     *
     * @param pointA The starting location
     * @param pointB The ending location
     * @param duration The time taken to travel from pointA to pointB
     * @return true if it is probable that the distance between pointA and pointB could be covered in the given
     *         duration, false otherwise.
     */
    public boolean isDistanceCoveredProbableWithin(
        final Location pointA,
        final Location pointB,
        final Duration duration
    ) {
        // Here be dragons
        return true;
    }

    @Override
    public void afterPropertiesSet() {
        if (INSTANCE == null) {
            INSTANCE = this;
        }
    }

    public static GlobalPositioningSystemService getInstance() {
        if (INSTANCE == null) {
            throw new IllegalStateException(
                "Expected GlobalPositioningSystemService to be initialized. Please check Spring context configuration."
            );
        }
        return INSTANCE;
    }
}
