CREATE TYPE order_side AS ENUM ('BUY', 'SELL');
CREATE TYPE order_status AS ENUM ('PENDING', 'FILLED', 'CANCELLED');

CREATE TABLE accounts (
	account_id BIGINT GENERATED ALWAYS AS IDENTITY (START WITH 1000 INCREMENT BY 1) PRIMARY KEY,
	holder_name TEXT NOT NULL,
	cash_balance NUMERIC(12, 2) NOT NULL DEFAULT 0.00,
	reserved_balance NUMERIC(12, 2) NOT NULL DEFAULT 0.00
);

CREATE TABLE orders (
    event_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    order_id BIGINT GENERATED ALWAYS AS IDENTITY NOT NULL,
    account_id BIGINT NOT NULL REFERENCES accounts(account_id),
    symbol VARCHAR(10) NOT NULL,
    side order_side NOT NULL,
    quantity INTEGER NOT NULL,
    price NUMERIC(12, 2) NOT NULL,
    status order_status NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
