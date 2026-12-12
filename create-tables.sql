DROP TRIGGER IF EXISTS trg_stock_price_update ON stock;
DROP TRIGGER IF EXISTS trg_transactions_change ON transactions;
DROP TRIGGER IF EXISTS trg_portfolio_goal_sync ON portfolio;

DROP FUNCTION IF EXISTS fn_stock_price_update();
DROP FUNCTION IF EXISTS fn_apply_transaction_change(); 
DROP FUNCTION IF EXISTS fn_recalc_portfoio_totals(VARCHAR);
DROP FUNCTION IF EXISTS fn_recalc_user_goal_totals(VARCHAR);

DROP TABLE IF EXISTS users CASCADE; 
DROP TABLE IF EXISTS sector CASCADE; 
DROP TABLE IF EXISTS stock CASCADE;
DROP TABLE IF EXISTS portfolio CASCADE; 
DROP TABLE IF EXISTS transactions CASCADE;
DROP TABLE IF EXISTS investment_goal CASCADE;

CREATE TABLE users (
    user_id VARCHAR(50) PRIMARY KEY,
    password VARCHAR(300) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL
);


CREATE TABLE sector (
    sector_id VARCHAR(20) PRIMARY KEY,
    sector_name VARCHAR(50) NOT NULL UNIQUE, 
    description TEXT
);

CREATE TABLE stock (
    ticker_symbol VARCHAR(10) PRIMARY KEY,
    company_name VARCHAR(100) NOT NULL,
    current_price NUMERIC NOT NULL CHECK (current_price >= 0),
    closing_price NUMERIC NOT NULL CHECK (closing_price >= 0),
    sector_id VARCHAR(50) NOT NULL,
    FOREIGN KEY (sector_id) REFERENCES sector(sector_id) ON UPDATE CASCADE
);


CREATE TABLE portfolio (
    portfolio_id VARCHAR(50) PRIMARY KEY,
    user_id VARCHAR(50) NOT NULL,
    portfolio_name VARCHAR(100) NOT NULL,
    description TEXT,
    total_value NUMERIC DEFAULT 0 CHECK (total_value >=0) NOT NULL,
    total_loss NUMERIC DEFAULT 0 CHECK (total_loss >=0) NOT NULL,
   UNIQUE (user_id, portfolio_name),
    FOREIGN KEY (user_id) REFERENCES users ON DELETE CASCADE
);


CREATE TABLE transactions(
    transaction_id VARCHAR(50) PRIMARY KEY,
    portfolio_id VARCHAR(50) NOT NULL,
    user_id VARCHAR(50) NOT NULL,
    ticker_symbol VARCHAR(10) NOT NULL,
    transaction_type VARCHAR(10) CHECK(transaction_type IN ('BUY', 'SELL')),
    quantity INTEGER NOT NULL CHECK (quantity > 0),
    price_per_share INTEGER CHECK (price_per_share >=0) NOT NULL,
    fee INTEGER DEFAULT 0 CHECK (fee >= 0) ,
    transaction_date DATE DEFAULT CURRENT_DATE NOT NULL,
    FOREIGN KEY (portfolio_id) REFERENCES portfolio ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users ON DELETE CASCADE,
    FOREIGN KEY (ticker_symbol) REFERENCES stock
);

CREATE TABLE investment_goal(
    user_id VARCHAR(50) PRIMARY KEY,
    first_name VARCHAR(50) NOT NULL, 
    last_name VARCHAR(50) NOT NULL, 
	total_value  INTEGER DEFAULT 0,
	target_value INTEGER NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users ON DELETE CASCADE
);

-- creating functions --
CREATE OR REPLACE FUNCTION fn_recalc_user_goal_total(p_user_id VARCHAR) 
RETURNS VOID AS $$
DECLARE 
v_total_val NUMERIC(14, 2);
BEGIN 
SELECT COALESCE(SUM(total_value), 0) 
INTO v_total_val 
FROM portfolio 
WHERE user_id = p_user_id; 
    UPDATE investment_goal 
SET total_value = ROUND(v_total_val, 2) 
WHERE user_id = p_user_id;
 END;
 $$ LANGUAGE plpgsql;

CREATE OR REPLACE FUNCTION fn_recalc_portfoio_totals(p_pid VARCHAR)
RETURNS VOID AS $$
DECLARE
val NUMERIC(14, 2) := 0;
loss NUMERIC(14, 2) := 0;
uid VARCHAR(50);
BEGIN
    select user_id into uid from portfolio where portfolio_id = p_pid;

    select
        coalesce(sum(case when net_q > 0 then net_q * current_price else 0 end), 0),
        coalesce(sum(case when net_q > 0 and cost_sum > net_q * current_price
                          then cost_sum - (net_q * current_price)
                          else 0 end), 0)
    into val, loss
    from (
        select t.ticker_symbol, s.current_price,
            sum(case when t.transaction_type = 'BUY' then t.quantity else -t.quantity end) as net_q,
            sum(case when t.transaction_type = 'BUY' then (t.quantity * t.price_per_share) + t.fee else 0 end) as cost_sum
        from transactions t
        join stock s on t.ticker_symbol = s.ticker_symbol
        where t.portfolio_id = p_pid
        group by t.ticker_symbol, s.current_price
    ) t1;

    update portfolio set total_value = round(val, 2), total_loss = round(loss, 2)
    where portfolio_id = p_pid;

    if uid is not null then
        perform fn_recalc_user_goal_total(uid);
    end if;
END;
$$ LANGUAGE plpgsql;

CREATE OR REPLACE FUNCTION fn_apply_transaction_change()
RETURNS TRIGGER AS $$
BEGIN
    if TG_OP = 'DELETE' then
        perform fn_recalc_portfoio_totals(OLD.portfolio_id);
        RETURN OLD;
    else
        perform fn_recalc_portfoio_totals(NEW.portfolio_id);
        RETURN NEW;
    end if;
END;
$$ LANGUAGE plpgsql;

CREATE OR REPLACE FUNCTION fn_stock_price_update()
RETURNS TRIGGER AS $$
DECLARE
r RECORD;
BEGIN
    if NEW.current_price <> OLD.current_price then
        for r in select distinct portfolio_id from transactions where ticker_symbol = NEW.ticker_symbol loop
            perform fn_recalc_portfoio_totals(r.portfolio_id);
        end loop;
    end if;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE OR REPLACE FUNCTION fn_portfolio_goal_sync()
RETURNS TRIGGER AS $$
BEGIN
    if TG_OP = 'DELETE' then
        perform fn_recalc_user_goal_total(OLD.user_id);
        RETURN OLD;
    else
        perform fn_recalc_user_goal_total(NEW.user_id);
        RETURN NEW;
    end if;
END;
$$ LANGUAGE plpgsql;

COPY users (
	user_id,
	password,
	email,
    first_name,
    last_name)
FROM 'C:/Users/Public/cs166/user_info.txt'
WITH DELIMITER ',';

COPY sector (
	sector_id,
	sector_name,
	description)
FROM 'C:/Users/Public/cs166/sector.txt'
WITH DELIMITER ';';

COPY stock (
	ticker_symbol,
	company_name,
	current_price,
    closing_price,
    sector_id)
FROM 'C:/Users/Public/cs166/stocks.txt'
WITH DELIMITER ',';

COPY portfolio (
	portfolio_id,
	user_id,
	portfolio_name,
    description,
    total_value,
    total_loss)
FROM 'C:/Users/Public/cs166/portfolio.txt'
WITH (DELIMITER ',', NULL '');

COPY transactions (
	transaction_id,
	portfolio_id,
    user_id,
	ticker_symbol,
    transaction_type,
    quantity,
    price_per_share,
    fee,
    transaction_date)
FROM 'C:/Users/Public/cs166/transaction.txt'
WITH DELIMITER ',';

COPY investment_goal(
    user_id,
    first_name,
    last_name,
	total_value,
	target_value)
FROM 'C:/Users/Public/cs166/investment_goal.txt'
WITH DELIMITER ',';

CREATE TRIGGER trg_transactions_change
AFTER INSERT OR UPDATE OR DELETE ON transactions
FOR EACH ROW
EXECUTE FUNCTION fn_apply_transaction_change();

CREATE TRIGGER trg_stock_price_update
AFTER UPDATE OF current_price ON stock
FOR EACH ROW
EXECUTE FUNCTION fn_stock_price_update();

CREATE TRIGGER trg_portfolio_goal_sync
AFTER INSERT OR UPDATE OF total_value OR DELETE ON portfolio
FOR EACH ROW
EXECUTE FUNCTION fn_portfolio_goal_sync();
