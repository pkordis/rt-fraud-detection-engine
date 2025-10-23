package com.shaype.interview.fde.model.analysis;

import com.shaype.interview.fde.model.service.CardDetails;
import com.shaype.interview.fde.model.service.Transaction;

import java.math.BigDecimal;
import java.util.Date;

public class TestUtilities {
    public static Transaction newTransaction(
        final CardDetails card,
        final String amount,
        final Date date
    ) {
        return Transaction.builder().card(card).amount(new BigDecimal(amount)).date(date).build();
    }
}
