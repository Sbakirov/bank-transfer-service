-- Initial accounts for testing transfers
INSERT INTO accounts (account_number, balance, active)
VALUES ('ACC1001', 1000.00, true),
       ('ACC1002', 500.00, true),
       ('ACC1003', 2000.00, true),
       ('ACC1004', 100.00, false)
ON CONFLICT (account_number) DO NOTHING;