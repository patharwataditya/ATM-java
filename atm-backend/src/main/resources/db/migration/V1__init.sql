CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    full_name VARCHAR(255) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE cards (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id),
    card_number VARCHAR(32) NOT NULL UNIQUE,
    pin_hash VARCHAR(255) NOT NULL,
    failed_attempts INT NOT NULL DEFAULT 0,
    locked_until TIMESTAMP NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE'
);

CREATE TABLE accounts (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id),
    type VARCHAR(20) NOT NULL,
    balance NUMERIC(19,2) NOT NULL DEFAULT 0,
    currency VARCHAR(10) NOT NULL DEFAULT 'INR',
    version INT NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    CONSTRAINT account_user_type UNIQUE (user_id, type)
);

CREATE TABLE transactions (
    id BIGSERIAL PRIMARY KEY,
    type VARCHAR(20) NOT NULL,
    amount NUMERIC(19,2) NOT NULL,
    currency VARCHAR(10) NOT NULL,
    from_account_id BIGINT NULL REFERENCES accounts(id),
    to_account_id BIGINT NULL REFERENCES accounts(id),
    status VARCHAR(20) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    description TEXT
);

CREATE INDEX idx_accounts_user ON accounts(user_id);
CREATE INDEX idx_transactions_from ON transactions(from_account_id);
CREATE INDEX idx_transactions_to ON transactions(to_account_id);

INSERT INTO users (id, full_name) VALUES
    (1, 'Amit Kumar'),
    (2, 'Priya Sharma');

INSERT INTO cards (id, user_id, card_number, pin_hash, status) VALUES
    (1, 1, '4111111111111111', '$2b$12$RA9qAse.W6Mwph2KwwduqOhd.VtKwZUCVHuhbxdWxIwp7nbHWmngC', 'ACTIVE'),
    (2, 2, '4222222222222222', '$2b$12$B04ECP5uBv8GKyMqoOVnZO2jcsY54WABLaXthNSzyVPxbtiGLC786', 'ACTIVE');

INSERT INTO accounts (id, user_id, type, balance, currency) VALUES
    (1, 1, 'CURRENT', 1200.00, 'INR'),
    (2, 1, 'SAVINGS', 8000.00, 'INR'),
    (3, 2, 'CURRENT', 900.00, 'INR'),
    (4, 2, 'SAVINGS', 2500.00, 'INR');
