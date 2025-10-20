package com.shaype.interview.fde.event;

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
import java.util.Iterator;
import java.util.Spliterator;
import java.util.Spliterators;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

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

    @Override
    public void run(final ApplicationArguments args) throws Exception {
        // Clear cache
        transactionCachingRepository.clear();

        // Load data
//        Iterator<Path> iterator = Paths.get("data/transactions").iterator();
//        StreamSupport.stream()
//        Paths.get("data/transactions").iterator();
//        StreamSupport.stream(
//            Spliterators.spliteratorUnknownSize(sourceIterator, Spliterator.ORDERED),
//            false)
//        Paths.get("data/transactions").toFile(;
        try (final Stream<String> jsonLines = Files.lines(Paths.get("data/4111111111111111_transactions.json"))) {
            jsonLines.forEach(this::sendTransaction);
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
