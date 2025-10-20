package com.shaype.interview.fde.model.event;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class PointOfSale {
    private String guid;
    private String businessRegistrationNumber;
    private Location location;
    private boolean isOnline;

    @Data
    public static class Location {
        private BigDecimal latitude;
        private BigDecimal longitude;
        private AccuracyLevel accuracyLevel;

        public enum AccuracyLevel {
            COUNTRY,
            STATE,
            CITY,
            STREET,
            BUILDING
        }
    }
}
