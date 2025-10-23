package com.shaype.interview.fde.util;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.temporal.TemporalUnit;
import java.util.Date;
import java.util.TimeZone;

import static java.time.LocalDateTime.now;

public class DateUtilities {
    public static void setLocalTimeZoneToUTC() {
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
    }

    public static Date toUtc(final LocalDateTime localDateTime) {
        final ZonedDateTime zonedDateTime = localDateTime.atZone(ZoneId.systemDefault());
        return Date.from(zonedDateTime.toInstant());
    }

    public static Date fromNowUtc(final int amount, final TemporalUnit temporalUnit) {
        if (amount == 0) {
            return new Date();
        }
        final boolean before = amount < 0;
        final int absoluteAmount = Math.abs(amount);
        return toUtc(before ? now().minus(absoluteAmount, temporalUnit) : now().plus(absoluteAmount, temporalUnit));
    }
}
