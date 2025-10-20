package com.shaype.interview.fde.model.event;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
public class Transaction {
    private String guid;
    private BigDecimal amount;
    private CardDetails card;
    private PointOfSale pointOfSale;
    private Date date;
}
