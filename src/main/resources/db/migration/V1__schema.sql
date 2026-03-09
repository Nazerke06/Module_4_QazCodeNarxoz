CREATE TABLE products (
                          id CHAR(36) PRIMARY KEY,
                          code VARCHAR(50) UNIQUE NOT NULL,
                          name VARCHAR(255) NOT NULL,
                          category VARCHAR(100) NOT NULL,
                          is_active BOOLEAN DEFAULT true,
                          created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE users (
                       id CHAR(36) PRIMARY KEY,
                       external_id VARCHAR(100),
                       email VARCHAR(255) UNIQUE NOT NULL,
                       full_name VARCHAR(255) NOT NULL,
                       country VARCHAR(50),
                       created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE merchants (
                           id CHAR(36) PRIMARY KEY,
                           code VARCHAR(50) UNIQUE NOT NULL,
                           name VARCHAR(255),
                           mcc VARCHAR(10),
                           country VARCHAR(50),
                           created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE agents (
                        id CHAR(36) PRIMARY KEY,
                        code VARCHAR(50) UNIQUE NOT NULL,
                        name VARCHAR(255),
                        type VARCHAR(50),
                        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE fee (
                     id CHAR(36) PRIMARY KEY,
                     merchant_id CHAR(36),
                     agent_id CHAR(36),
                     product_id CHAR(36),
                     currency VARCHAR(10),
                     calc_type VARCHAR(20),
                     rate DECIMAL(10,4),
                     fixed_amount DECIMAL(18,2),
                     min_amount DECIMAL(18,2),
                     max_amount DECIMAL(18,2),

                     FOREIGN KEY (merchant_id) REFERENCES merchants(id),
                     FOREIGN KEY (agent_id) REFERENCES agents(id),
                     FOREIGN KEY (product_id) REFERENCES products(id)
);

CREATE TABLE transactions (
                              id CHAR(36) PRIMARY KEY,
                              tx_id VARCHAR(50) UNIQUE,
                              created_at TIMESTAMP,
                              finished_at TIMESTAMP,
                              buyer_user_id CHAR(36),
                              merchant_id CHAR(36),
                              agent_id CHAR(36),
                              product_id CHAR(36),
                              amount DECIMAL(18,2),
                              currency VARCHAR(10),
                              status VARCHAR(30),
                              result_code VARCHAR(30),
                              success BOOLEAN,

                              FOREIGN KEY (buyer_user_id) REFERENCES users(id),
                              FOREIGN KEY (merchant_id) REFERENCES merchants(id),
                              FOREIGN KEY (agent_id) REFERENCES agents(id),
                              FOREIGN KEY (product_id) REFERENCES products(id)
);

CREATE TABLE merchant_products (
                                   merchant_id CHAR(36),
                                   product_id CHAR(36),
                                   PRIMARY KEY (merchant_id, product_id)
);

CREATE TABLE agent_merchants (
                                 agent_id CHAR(36),
                                 merchant_id CHAR(36),
                                 PRIMARY KEY (agent_id, merchant_id)
);