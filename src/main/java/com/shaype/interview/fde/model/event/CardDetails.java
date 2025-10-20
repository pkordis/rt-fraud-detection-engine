package com.shaype.interview.fde.model.event;

import lombok.Data;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.Date;

@Data
public class CardDetails {
    @Getter(lazy = true)
    private final String guid = initGuid();

    private String number;
    private String holderName;
    private Date expirationDate;
    private String cvv;
    private Network network;
    private Type type;
    private BigDecimal creditLimit;
    private BigDecimal dailyLimit;

    private String initGuid() {
        return getNumber() + getCvv();
    }

    public enum Network {
        VISA,
        MASTERCARD,
        AMEX,
        DISCOVER
    }

    public enum Type {
        DEBIT,
        CREDIT,
        PREPAID
    }
}
