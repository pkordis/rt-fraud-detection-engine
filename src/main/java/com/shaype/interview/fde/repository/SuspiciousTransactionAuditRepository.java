package com.shaype.interview.fde.repository;

import com.shaype.interview.fde.model.repository.SuspiciousTransactionAudit;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository interface for managing SuspiciousTransactionAudit entities. Implementation-less approach to dealing with
 * the Postgres RDB, leveraging Spring Data's CrudRepository for basic CRUD operations.
 */
@Repository
public interface SuspiciousTransactionAuditRepository extends CrudRepository<SuspiciousTransactionAudit, Long> {
}
