CREATE TYPE order_side AS ENUM ('BUY', 'SELL');
CREATE TYPE order_status AS ENUM ('PENDING', 'FILLED', 'CANCELLED');

CREATE TABLE accounts (
	account_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
	holder_name TEXT NOT NULL,
	cash_balance NUMERIC(12, 2) NOT NULL DEFAULT 0.00,
	reserved_balance NUMERIC(12, 2) NOT NULL DEFAULT 0.00
);

CREATE TABLE orders (
    order_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    account_id UUID NOT NULL REFERENCES accounts(account_id),
    symbol VARCHAR(10) NOT NULL,
    side order_side NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE order_events (
    event_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    order_id UUID NOT NULL REFERENCES orders(order_id),
    quantity INTEGER NOT NULL,
    price NUMERIC(12, 2) NOT NULL,
    status order_status NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE trades (
    trade_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    symbol VARCHAR(10) NOT NULL,
    buy_order_id UUID NOT NULL REFERENCES orders(order_id),
    sell_order_id UUID NOT NULL REFERENCES orders(order_id),
    buyer_account_id UUID NOT NULL REFERENCES accounts(account_id),
    seller_account_id UUID NOT NULL REFERENCES accounts(account_id),
    quantity INTEGER NOT NULL,
    price NUMERIC(12, 2) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
