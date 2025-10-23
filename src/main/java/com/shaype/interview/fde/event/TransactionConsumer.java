package com.shaype.interview.fde.event;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shaype.interview.fde.service.FraudAnalysisService;
import com.shaype.interview.fde.model.service.Transaction;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class TransactionConsumer {
    private final FraudAnalysisService fraudAnalysisService;
    private final ObjectMapper objectMapper;

    /**
     * Consumer of Card Transaction data. Dispatches the parsed {@link Transaction} message to
     * the {@link FraudAnalysisService} which will perform risk analysis based on historical transaction data on the
     * card. If the likelihood of fraud (risk) on the subject transaction is found quite high, the analysis result is
     * audited.
     * <br><br>
     * <b><u>Important Notes:</u></b><br>
     * For simplicity, the entire analysis lifecycle assumes that each new transaction on the same card follows the last
     * process one chronologically. This is to keep the entire implementation as simple and the performance as good as
     * possible. It is not expected for 2 or more transactions (on the same card) to occur within a window of a few
     * milliseconds. If the initial models' training is achieved via bulk-loading data through this topic where the
     * chronological order of the transactions cannot be guaranteed
     *
     * @param message A string representation of a JSON conforming to the {@link Transaction} model.
     */
    @KafkaListener(
        topics = "card-transaction-topic",
        groupId = "card-transaction-group"
    )
    public void processMessage(final String message) {
        log.debug("Received message: {}", message);
        // TODO: Investigate if masking of sensitive data is required before logging.
        try {
            final Transaction transaction = objectMapper.readValue(message, Transaction.class);
            fraudAnalysisService.analyzeTransaction(transaction);
        } catch (final Exception e) {
            log.error("Failed to process message: {}", message, e);
            // TODO: Implement writing to dead letter queue.
            // Failure to (repeatedly) do so should trigger a mechanism with low chances of failure like sending an
            // email or writing to a file in a network mount.
        }
    }
}
