package com.shaype.interview.fde.service;

import com.shaype.interview.fde.model.analysis.CardTransactionAnalysisModel;
import com.shaype.interview.fde.model.analysis.RiskScore;
import com.shaype.interview.fde.model.repository.SuspiciousTransactionAudit;
import com.shaype.interview.fde.model.service.Transaction;
import com.shaype.interview.fde.repository.SuspiciousTransactionAuditRepository;
import com.shaype.interview.fde.repository.TransactionCachingRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class FraudAnalysisService {
    private final TransactionCachingRepository transactionCachingRepository;
    private final SuspiciousTransactionAuditRepository suspiciousTransactionAuditRepository;

    public void analyzeTransaction(final Transaction transaction) {
        if (!transactionCachingRepository.hasTransactionByCardGuid(transaction)) {
            final List<Transaction> transactionsStack = transactionCachingRepository
                .cacheByCardGuidAndGetAvailable(transaction);
            final Transaction lastTransaction = transactionsStack.remove(transactionsStack.size() - 1);
            final CardTransactionAnalysisModel cardTransactionAnalysisModel = new CardTransactionAnalysisModel(
                transactionsStack
            );
            if (cardTransactionAnalysisModel.isSufficientlyTrained()) {
                log.debug(
                    "The model for card {} was trained with {} transactions available",
                    transaction.getCard().getGuid(),
                    transactionsStack.size()
                );
                final RiskScore riskScore = cardTransactionAnalysisModel.calculateRiskScore(lastTransaction);
                if (riskScore.getScore() > 66) {
                    log.warn(
                        "High risk transaction detected! Transaction: {} for card: {} has risk score: {}%",
                        lastTransaction.getGuid(),
                        transaction.getCard().getGuid(),
                        riskScore.getScore()
                    );
                    final SuspiciousTransactionAudit auditRecord = SuspiciousTransactionAudit
                        .builder()
                        .cardGuid(transaction.getCard().getGuid())
                        .transactionGuid(transaction.getGuid())
                        .riskScore(riskScore.getScore())
                        .model(riskScore.getCalculationModel().toString())
                        .auditedAt(new Date())
                        .build();
                    suspiciousTransactionAuditRepository.save(auditRecord);
                } else {
                    log.debug(
                        "Transaction: {} for card: {} has a low risk score of: {}% so not audited",
                        lastTransaction.getGuid(),
                        transaction.getCard().getGuid(),
                        riskScore.getScore()
                    );
                }
            } else {
                log.debug(
                    "Model not sufficiently trained for card: {}. Transactions available: {}",
                    transaction.getCard().getGuid(),
                    transactionsStack.size()
                );
            }
        } else {
            log.debug(
                "Transaction: {} already processed for card: {}",
                transaction.getGuid(),
                transaction.getCard().getGuid()
            );
        }
    }
}
