package com.shaype.interview.fde.model.service;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PointOfSale {
    private String guid;
    private String businessRegistrationNumber;
    private Location location;
    private boolean isOnline;
}
