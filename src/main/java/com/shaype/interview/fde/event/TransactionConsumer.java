package com.shaype.interview.fde.event;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shaype.interview.fde.facade.FraudAnalysisFacade;
import com.shaype.interview.fde.model.event.Transaction;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class TransactionConsumer {
    private final FraudAnalysisFacade fraudAnalysisFacade;
    private final ObjectMapper objectMapper;

    @KafkaListener(
        topics = "card-transaction-topic",
        groupId = "card-transaction-group"
    )
    public void processMessage(final String message) {
        log.debug("Received message: {}", message);
        // TODO: Investigate if masking of sensitive data is required before logging.
        try {
            final Transaction transaction = objectMapper.readValue(message, Transaction.class);
            fraudAnalysisFacade.analyzeTransaction(transaction);
        } catch (final Exception e) {
            log.error("Failed to process message: {}", message, e);
            // TODO: Implement writing to dead letter queue.
            // Failure to (repeatedly) do so should trigger a mechanism with low chances of failure like sending an
            // email or writing to a file in a network mount.
        }
    }
}
