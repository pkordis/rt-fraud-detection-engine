package com.shaype.interview.fde.model.service;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Location {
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
