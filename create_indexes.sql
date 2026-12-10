
DROP INDEX IF EXISTS idx_transaction_portfolio;
BEGIN;
--EXPLAIN ANALYZE
-- For query 1.
DROP INDEX IF EXISTS idx_transaction_date;
BEGIN;
-- EXPLAIN ANALYZE
-- – for query 2.
DROP INDEX IF EXISTS idx_transaction_portfolio;
BEGIN;
-- EXPLAIN ANALYZE
-- – for query 3.


Roll back;
commit;



--AFTER
CREATE INDEX idx_transaction_portfolio ON transactions(portfolio_id);
BEGIN;
-- EXPLAIN ANALYZE
-- –- For query 1.
CREATE INDEX idx_transaction_date ON transactions(transaction_date);
BEGIN;
-- EXPLAIN ANALYZE
-- – for query 2.
CREATE INDEX idx_transaction_portfolio ON transactions(portfolio_id);
BEGIN;
-- EXPLAIN ANALYZE
-- – for query 3
