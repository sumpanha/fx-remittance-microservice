CREATE TABLE wallets (
    id                UUID PRIMARY KEY,
    owner_id          VARCHAR(100) NOT NULL,
    currency          VARCHAR(3) NOT NULL,
    balance           NUMERIC(19,4) NOT NULL DEFAULT 0.0000 CHECK (balance >= 0),

    created_at        TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at        TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_owner_currency UNIQUE (owner_id, currency)
);

CREATE TABLE ledger_entries (
    id                 UUID PRIMARY KEY,
    transfer_id        UUID NOT NULL,
    wallet_id          UUID NOT NULL,
    entry_type         VARCHAR(10) NOT NULL CHECK (entry_type IN ('DEBIT', 'CREDIT')),
    amount             NUMERIC(19,4) NOT NULL CHECK ( amount > 0 ),
    currency           VARCHAR(3) NOT NULL,
    balance_after      NUMERIC(19,4) NOT NULL,
    reference          VARCHAR(255),
    created_at         TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_ledger_entries_wallet_id ON ledger_entries(wallet_id);
CREATE INDEX idx_ledger_entries_transfer_id ON ledger_entries(transfer_id);

CREATE TABLE idempotency_records (
    idempotency_key    VARCHAR(128) PRIMARY KEY,
    transfer_id        UUID NOT NULL,
    status             VARCHAR(20) NOT NULL,
    created_at         TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);