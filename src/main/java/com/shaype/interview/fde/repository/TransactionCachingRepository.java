package com.shaype.interview.fde.repository;

import com.shaype.interview.fde.model.service.Transaction;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.ListOperations;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@RequiredArgsConstructor
public class TransactionCachingRepository {
    private final RedisTemplate<String, Transaction> redisTemplateForTransaction;

    public boolean hasTransactionByCardGuid(final Transaction transaction) {
        final String cardGuid = transaction.getCard().getGuid();
        final Long index = redisTemplateForTransaction.opsForList().indexOf(cardGuid, transaction);
        return index != null;
    }

    public List<Transaction> cacheByCardGuidAndGetAvailable(final Transaction transaction) {
        final String cardGuid = transaction.getCard().getGuid();
        final ListOperations<String, Transaction> listOperations = redisTemplateForTransaction.opsForList();
        // Do cache and get index
        final Long indexOfThisTransaction = listOperations.rightPush(cardGuid, transaction);
        if (indexOfThisTransaction == null) {
            throw new RuntimeException("Element used in pipeline or transaction. Check the caching strategy used");
        }
        return listOperations.range(cardGuid, 0, indexOfThisTransaction);
    }

    public void clear() {
        redisTemplateForTransaction
            .keys("*")
            .forEach(redisTemplateForTransaction::delete);
    }
}
