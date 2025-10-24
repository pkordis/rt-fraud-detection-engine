package com.shaype.interview.fde.model.service;

import lombok.*;

import java.math.BigDecimal;
import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CardDetails {
    @Getter(lazy = true)
    private final String guid = initGuid();

    private String number;
    private String holderName;
    private Date expirationDate;
    private String cvv;
    private Network network;
    private Type type;
    private BigDecimal limit; // when type == CREDIT, this represents the credit limit, otherwise the daily spend limit

    private String initGuid() {
        return getNumber() + ":" + getCvv();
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
