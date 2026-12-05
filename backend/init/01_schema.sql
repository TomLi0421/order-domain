CREATE TABLE accounts (
	account_id BIGINT GENERATED ALWAYS AS IDENTITY (START WITH 1000 INCREMENT BY 1) PRIMARY KEY,
	holder_name TEXT not null,
	cash_balance NUMERIC(12, 2) NOT NULL DEFAULT 0.00,
	reserved_balance NUMERIC(12, 2) NOT NULL DEFAULT 0.00
);

INSERT INTO accounts (holder_name, cash_balance, reserved_balance) VALUES ('tom', 10000, 0);