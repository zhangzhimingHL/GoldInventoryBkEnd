DROP TABLE IF EXISTS gold_trade_flow;
DROP TABLE IF EXISTS gold_inventory_summary;
DROP TABLE IF EXISTS gold_customer;
DROP TABLE IF EXISTS gold_spec;

CREATE TABLE gold_spec (
    spec_id INT AUTO_INCREMENT PRIMARY KEY,
    product_name VARCHAR(100) NOT NULL,
    product_type VARCHAR(50) NOT NULL,
    pure_gold_rate DECIMAL(5,2) NOT NULL,
    market_price DECIMAL(10,2) NOT NULL,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE gold_customer (
    customer_id INT AUTO_INCREMENT PRIMARY KEY,
    customer_name VARCHAR(50) NOT NULL,
    customer_phone VARCHAR(20) NOT NULL UNIQUE,
    customer_address VARCHAR(200) DEFAULT '',
    customer_source VARCHAR(50) DEFAULT '',
    last_trade_time TIMESTAMP NULL,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE gold_inventory_summary (
    summary_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    spec_id INT NOT NULL UNIQUE,
    total_weight DECIMAL(12,2) NOT NULL DEFAULT 0,
    total_pieces INT NOT NULL DEFAULT 0,
    last_trade_time TIMESTAMP NULL,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE gold_trade_flow (
    flow_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    spec_id INT NOT NULL,
    business_type TINYINT NOT NULL,
    weight_g DECIMAL(10,2) NOT NULL,
    piece_count INT NOT NULL,
    purchase_price DECIMAL(10,2) NOT NULL DEFAULT 0,
    sell_price DECIMAL(10,2) NOT NULL DEFAULT 0,
    profit DECIMAL(5,2) NOT NULL DEFAULT 0,
    total_amount DECIMAL(5,2) NOT NULL DEFAULT 0,
    business_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    operator VARCHAR(50),
    operator_id INT,
    customer_id INT,
    remark VARCHAR(500) DEFAULT '',
    create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
