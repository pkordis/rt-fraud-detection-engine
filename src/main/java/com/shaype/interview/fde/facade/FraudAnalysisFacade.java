package com.shaype.interview.fde.facade;

import com.shaype.interview.fde.model.event.Transaction;
import com.shaype.interview.fde.repository.TransactionCachingRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class FraudAnalysisFacade {
    private final TransactionCachingRepository transactionCachingRepository;

    public void analyzeTransaction(final Transaction transaction) {
        if (!transactionCachingRepository.hasTransactionByCardGuid(transaction)) {
            final List<Transaction> transactionsStack = transactionCachingRepository.cacheByCardGuidAndGetAvailable(
                transaction
            );
            System.out.println("transactionsStack size: " + transactionsStack.size());
        } else {
            log.debug(
                "Transaction: {} already processed for card: {}",
                transaction.getGuid(),
                transaction.getCard().getGuid()
            );
        }
    }
}
