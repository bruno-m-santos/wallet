-- Criação da tabela de usuários
CREATE TABLE IF NOT EXISTS users (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(150) UNIQUE NOT NULL
);

-- Criação da tabela de carteiras
CREATE TABLE IF NOT EXISTS wallets (
    user_id BIGINT PRIMARY KEY,
    balance NUMERIC(19, 2) NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    CONSTRAINT fk_wallet_user FOREIGN KEY (user_id) REFERENCES users(id)
);

-- Criação do tipo enum para tipo de transação
DO $$ BEGIN
    CREATE TYPE transaction_type AS ENUM ('DEPOSIT', 'WITHDRAW', 'TRANSFER');
EXCEPTION
    WHEN duplicate_object THEN null;
END $$;

-- Criação da tabela de transações
CREATE TABLE IF NOT EXISTS transactions (
    id BIGSERIAL PRIMARY KEY,
    wallet_id BIGINT NOT NULL,
    type transaction_type NOT NULL,
    amount NUMERIC(19, 2) NOT NULL,
    timestamp TIMESTAMP NOT NULL DEFAULT NOW(),
    description VARCHAR(255),
    destination_wallet_id BIGINT,

    CONSTRAINT fk_tx_wallet FOREIGN KEY (wallet_id) REFERENCES wallets(user_id),
    CONSTRAINT fk_tx_destination_wallet FOREIGN KEY (destination_wallet_id) REFERENCES wallets(user_id)
);