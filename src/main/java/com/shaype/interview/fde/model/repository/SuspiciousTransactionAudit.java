package com.shaype.interview.fde.model.repository;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table("suspicious_transaction_audit")
public class SuspiciousTransactionAudit {
    @Id
    private Long id;
}
