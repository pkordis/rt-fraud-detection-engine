CREATE TABLE IF NOT EXISTS suspicious_transaction_audit (
    id SERIAL PRIMARY KEY,
    card_guid VARCHAR(30),
    model VARCHAR(120),
    audited_at TIMESTAMP,
    transaction_guid VARCHAR(80),
    risk_score INTEGER
);
