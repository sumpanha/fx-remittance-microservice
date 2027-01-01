CREATE TABLE remittances (
    id                  UUID PRIMARY KEY,
    idempotency_key     VARCHAR(128) NOT NULL UNIQUE,
    quote_id            UUID NOT NULL,
    from_wallet_id      UUID NOT NULL,
    to_wallet_id        UUID NOT NULL,
    source_currency     VARCHAR(3) NOT NULL,
    target_currency     VARCHAR(3) NOT NULL,
    source_amount       NUMERIC(19, 4) NOT NULL,
    target_amount       NUMERIC(19, 4) NOT NULL,
    exchange_rate       NUMERIC(19, 8) NOT NULL,
    ledger_transfer_id  UUID,
    status              VARCHAR(20) NOT NULL,
    failure_reason      VARCHAR(255),
    created_at          TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);
