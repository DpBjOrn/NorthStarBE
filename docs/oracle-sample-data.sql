-- Sample data for a complete July 2026 bill. Run after oracle-schema.sql.
-- Expected total for C1001: INR 359.00 (15 IMPS x 5, 4 ATM x 21, 2 cheque books x 100).
INSERT INTO products (product_code, product_name, description, category, status, created_at, updated_at)
VALUES ('FUND_TRANSFER', 'Fund transfers', 'IMPS, NEFT and RTGS transfer service', 'PAYMENTS', 'ACTIVE', SYSTIMESTAMP,
        SYSTIMESTAMP);
INSERT INTO products (product_code, product_name, description, category, status, created_at, updated_at)
VALUES ('NON_HOME_ATM_WITHDRAWAL', 'Non-home-bank ATM withdrawal', 'Chargeable use of another bank''s ATM', 'ATM',
        'ACTIVE', SYSTIMESTAMP, SYSTIMESTAMP);
INSERT INTO products (product_code, product_name, description, category, status, created_at, updated_at)
VALUES ('CHEQUE_BOOK', 'Cheque book request', 'Cheque book issuance requests', 'CHEQUE', 'ACTIVE', SYSTIMESTAMP,
        SYSTIMESTAMP);

INSERT INTO customers (customer_id, customer_name, address, contact_number, email, status)
VALUES ('C1001', 'Asha Patel', 'Mumbai', '9000000001', 'asha@example.test', 'ACTIVE');

INSERT INTO customer_products (customer_id, product_code, account_number, effective_from, effective_to, status)
VALUES ('C1001', 'FUND_TRANSFER', 'ACC1001', DATE '2026-01-01', NULL, 'ACTIVE');
INSERT INTO customer_products (customer_id, product_code, account_number, effective_from, effective_to, status)
VALUES ('C1001', 'NON_HOME_ATM_WITHDRAWAL', 'ACC1001', DATE '2026-01-01', NULL, 'ACTIVE');
INSERT INTO customer_products (customer_id, product_code, account_number, effective_from, effective_to, status)
VALUES ('C1001', 'CHEQUE_BOOK', 'ACC1001', DATE '2026-01-01', NULL, 'ACTIVE');

INSERT INTO billing_rules (product_code, transaction_type, channel, rule_type, free_quantity, rate_amount,
                           effective_from, effective_to, version, status)
VALUES ('FUND_TRANSFER', 'IMPS', 'MOBILE', 'FREE_QUANTITY_THEN_UNIT_FEE', 0, 5.00, DATE '2026-01-01', NULL, 1,
        'ACTIVE');
INSERT INTO billing_rules (product_code, transaction_type, channel, rule_type, free_quantity, rate_amount,
                           effective_from, effective_to, version, status)
VALUES ('NON_HOME_ATM_WITHDRAWAL', 'ATM_WITHDRAWAL', 'ATM', 'FREE_QUANTITY_THEN_UNIT_FEE', 0, 21.00, DATE '2026-01-01',
        NULL, 1, 'ACTIVE');
INSERT INTO billing_rules (product_code, transaction_type, channel, rule_type, free_quantity, rate_amount,
                           effective_from, effective_to, version, status)
VALUES ('CHEQUE_BOOK', 'CHEQUE_BOOK_REQUEST', 'BRANCH', 'FREE_QUANTITY_THEN_UNIT_FEE', 0, 100.00, DATE '2026-01-01',
        NULL, 1, 'ACTIVE');

INSERT INTO bank_transactions (transaction_date, customer_id, account_number, product_code, transaction_type, channel,
                               transaction_amount, quantity, transaction_reference, status)
SELECT DATE '2026-07-10',
       'C1001',
       'ACC1001',
       'FUND_TRANSFER',
       'IMPS',
       'MOBILE',
       1000.00,
       1,
       'IMPS-' || LEVEL,
       'POSTED'
FROM dual
CONNECT BY LEVEL <= 15;
INSERT INTO bank_transactions (transaction_date, customer_id, account_number, product_code, transaction_type, channel,
                               transaction_amount, quantity, transaction_reference, status)
SELECT DATE '2026-07-15',
       'C1001',
       'ACC1001',
       'NON_HOME_ATM_WITHDRAWAL',
       'ATM_WITHDRAWAL',
       'ATM',
       500.00,
       1,
       'ATM-' || LEVEL,
       'POSTED'
FROM dual
CONNECT BY LEVEL <= 4;
INSERT INTO bank_transactions (transaction_date, customer_id, account_number, product_code, transaction_type, channel,
                               transaction_amount, quantity, transaction_reference, status)
SELECT DATE '2026-07-20',
       'C1001',
       'ACC1001',
       'CHEQUE_BOOK',
       'CHEQUE_BOOK_REQUEST',
       'BRANCH',
       100.00,
       1,
       'CHEQUE-' || LEVEL,
       'POSTED'
FROM dual
CONNECT BY LEVEL <= 2;

COMMIT;
