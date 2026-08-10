-- Migration for an existing schema created from the earlier baseline.
-- Review and run once against APP_SERVICE before deploying this version.
CREATE TABLE products
(
    product_code VARCHAR2(50) PRIMARY KEY,
    product_name VARCHAR2(200)               NOT NULL,
    description  VARCHAR2(1000),
    category     VARCHAR2(50)                NOT NULL,
    status       VARCHAR2(20)                NOT NULL,
    created_at   TIMESTAMP(6) WITH TIME ZONE NOT NULL,
    updated_at   TIMESTAMP(6) WITH TIME ZONE
);

-- Preserve every existing code by creating a legacy catalog record before the foreign keys are added.
-- Rename/re-categorize these records through the product API after migration if needed.
INSERT INTO products (product_code, product_name, description, category, status, created_at, updated_at)
SELECT product_code, product_code, 'Migrated legacy product', 'LEGACY', 'ACTIVE', SYSTIMESTAMP, SYSTIMESTAMP
FROM (
    SELECT product_code FROM customer_products
    UNION
    SELECT product_code FROM bank_transactions
    UNION
    SELECT product_code FROM billing_rules
);

ALTER TABLE customer_products
    ADD CONSTRAINT fk_customer_products_product
        FOREIGN KEY (product_code) REFERENCES products (product_code);
ALTER TABLE bank_transactions
    ADD CONSTRAINT fk_bank_transactions_product
        FOREIGN KEY (product_code) REFERENCES products (product_code);
ALTER TABLE billing_rules
    ADD CONSTRAINT fk_billing_rules_product
        FOREIGN KEY (product_code) REFERENCES products (product_code);
ALTER TABLE bill_line_items
    ADD account_number VARCHAR2(50);
ALTER TABLE bills
    DROP CONSTRAINT uk_bills_customer_account_period;
ALTER TABLE bills
    ADD CONSTRAINT uk_bills_customer_period UNIQUE (customer_id, bill_month, bill_year);
