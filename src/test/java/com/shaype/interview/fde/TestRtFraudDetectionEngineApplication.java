package com.shaype.interview.fde;

import org.springframework.boot.SpringApplication;

public class TestRtFraudDetectionEngineApplication {

    public static void main(String[] args) {
        SpringApplication.from(RealTimeFraudDetectionEngineApplication::main).with(TestcontainersConfiguration.class).run(args);
    }

}
