package com.shaype.interview.fde;

import org.springframework.boot.autoconfigure.SpringBootApplication;

import static com.shaype.interview.fde.util.DateUtilities.setLocalTimeZoneToUTC;
import static org.springframework.boot.SpringApplication.run;

@SpringBootApplication
public class RealTimeFraudDetectionEngineApplication {
    public static void main(final String... args) {
        setLocalTimeZoneToUTC();
        run(
            RealTimeFraudDetectionEngineApplication.class,
            args
        );
    }
}
