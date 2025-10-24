package com.shaype.interview.fde.event;

import com.shaype.interview.fde.repository.SuspiciousTransactionAuditRepository;
import com.shaype.interview.fde.repository.TransactionCachingRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.DependsOn;
import org.springframework.context.annotation.Profile;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.stream.Stream;

@Slf4j
@Profile({
    "demo",
    "test"
})
@Component
@RequiredArgsConstructor
@DependsOn("transactionConsumer")
public class DemoDataTransactionProducer implements ApplicationRunner {
    private static final String TOPIC = "card-transaction-topic";
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final TransactionCachingRepository transactionCachingRepository;
    private final SuspiciousTransactionAuditRepository suspiciousTransactionAuditRepository;

    @Override
    public void run(final ApplicationArguments args) throws Exception {
        // Clear cache
        transactionCachingRepository.clear();

        // Clear audits
        suspiciousTransactionAuditRepository.deleteAll();

        // Load data
        try (final Stream<Path> files = Files.walk(Paths.get("data/transactions"))) {
            files.forEach(file -> {
                if (Files.isRegularFile(file) && file.toString().endsWith(".jsonl")) {
                    processFile(file);
                }
            });
        }
    }

    private void processFile(final Path path) {
        try (final Stream<String> jsonLines = Files.lines(path)) {
            jsonLines.forEach(this::sendTransaction);
        } catch (final Exception e) {
            log.error("Failed to process file: {}", path, e);
        }
    }

    public void sendTransaction(final String transaction) {
        try {
            kafkaTemplate.send(TOPIC, transaction);
            log.debug("Sent transaction to topic {}: {}", TOPIC, transaction);
        } catch (final Exception e) {
            log.error("Failed to send transaction: {}", transaction, e);
        }
    }
}
