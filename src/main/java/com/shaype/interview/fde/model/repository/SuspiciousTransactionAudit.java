package com.shaype.interview.fde.model.repository;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table("suspicious_transaction_audit")
public class SuspiciousTransactionAudit {
    @Id
    private Long id;

    @Column("card_guid")
    private String cardGuid;

    @Column("transaction_guid")
    private String transactionGuid;

    @Column("model")
    private String model;

    @Column("risk_score")
    private int riskScore;

    @Column("audited_at")
    private Date auditedAt;
}
