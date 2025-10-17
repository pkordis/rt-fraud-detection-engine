package com.shaype.interview.fde.repository;

import com.shaype.interview.fde.model.repository.SuspiciousTransactionAudit;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SuspiciousTransactionAuditRepository extends CrudRepository<SuspiciousTransactionAudit, Long> {
    // add query methods if needed, e.g. List<Transaction> findByReference(String reference);
}
