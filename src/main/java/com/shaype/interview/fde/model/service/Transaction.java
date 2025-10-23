package com.shaype.interview.fde.model.service;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Transaction {
    private String guid;
    private BigDecimal amount;
    private CardDetails card;
    private PointOfSale pointOfSale;
    private Date date;
}
