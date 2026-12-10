--Querey 1:  
--Calculate portfolio Value:  = ∑(Quantity of Each Asset × Current Market Price of the Asset) **USE INSERT/UPDATE TRIGGER
UPDATE portfolio p --cant directly use JOIN & GROUP BY directly under UPDATE, use subquery
SET total_value = COALESCE(( --https://www.w3schools.com/sql/func_sqlserver_coalesce.asp Use COLAESCE if newley created portfolio has no transactions, then set total value to 0
   SELECT SUM((CASE WHEN transaction_type = 'BUY'
               THEN t.quantity
               ELSE -t.quantity
               END * s.current_price)) --https://www.geeksforgeeks.org/sql/sql-case-statement/
           FROM transactions t
           JOIN stock s ON t.ticker_symbol = s.ticker_symbol
           WHERE t.portfolio_id = p.portfolio_id),0 );

-- --------------------------------------------------------------------------------------

--Querey 2: Transaction History  
--Find all transactions with a date and filter by trade type(buy/sell)
--ex. find a transaction that was made on october and that are 'buy' type, 
SELECT *
FROM transactions
WHERE transaction_date >= '2026-10-01' AND 
    transaction_date < '2026-11-01' AND
    transaction_type = 'BUY'
ORDER BY transaction_date;

--ex. find a transaction that was made on september and that are 'sell' type, 
SELECT *
FROM transactions
WHERE transaction_date >= '2026-09-01' AND 
    transaction_date < '2026-10-01' AND
    transaction_type = 'SELL'
ORDER BY transaction_date;

--------------------------------------------------------------------------------------

-- Query 3: stocks with > 50% loss in P0000001
-- ex) return percentage = ((price current - price purchased)/price purchased)*100
-- compare the return percentage if it is lower than -50 to give alert.
SELECT
    t.ticker_symbol,
    s.company_name,
    ROUND(((s.current_price - AVG(t.price_per_share)) / AVG(t.price_per_share)) * 100, 2) AS return_pct
FROM transactions t
JOIN stock s ON t.ticker_symbol = s.ticker_symbol
WHERE t.portfolio_id = 'P0000001'
  AND t.transaction_type = 'BUY'
GROUP BY t.ticker_symbol, s.company_name, s.current_price
HAVING ((s.current_price - AVG(t.price_per_share)) / AVG(t.price_per_share)) * 100 < -50;



--------------------------------------------------------------------------------------

-- Query 4: Find stocks that have not been bought
SELECT ticker_symbol, company_name, current_price
FROM stock
WHERE ticker_symbol NOT IN (
    SELECT ticker_symbol FROM transactions
)
ORDER BY ticker_symbol;

--------------------------------------------------------------------------------------

-- Query 5. Find the total invested by each stock sector  
SELECT sec.sector_name, SUM(t.price_per_share * t.quantity + t.fee) AS total_invested
FROM transactions t
JOIN stock s ON t.ticker_symbol = s.ticker_symbol
JOIN sector sec ON s.sector_id = sec.sector_id
WHERE t.transaction_type = 'BUY'
GROUP BY sec.sector_name
ORDER BY total_invested DESC;


--------------------------------------------------------------------------------------

--Query 6: Order the rank of the stock returns in the 1st portfolio in descending order

SELECT
    t.ticker_symbol,
    s.company_name,
    ROUND(((s.current_price - AVG(t.price_per_share)) / AVG(t.price_per_share)) * 100, 2) AS return_pct
FROM transactions t
JOIN stock s ON t.ticker_symbol = s.ticker_symbol
WHERE t.portfolio_id = 'P0000001'
  AND t.transaction_type = 'BUY'
GROUP BY t.ticker_symbol, s.company_name, s.current_price
ORDER BY return_pct DESC;

------------------------------------------------------------------------------------
Querey 7: Find the rate of reutrn (in percent) for each portfolio
Reference: https://www.investopedia.com/ask/answers/062215/how-do-i-calculate-my-portfolios-investment-returns-and-performance.asp
Formula: Return (%) = [((Today′s Current Price-Fees)−Yesterday′s Close)/Yesterday′s Close]×100
UPDATE portfolio p
            --SELECT SUM((s.current_price * t.quantity) - SUM(t.fee) - SUM(t.price_per_share * t.quantity)) / NULLIF(SUM(t.price_per_share * t. quanity),0) * 100
    SET percent_return = (
        SELECT ROUND (
        ((SUM(s.current_price * CASE WHEN transaction_type = 'BUY' THEN t.quantity ELSE -t.quantity END) 
        ---SUM(CASE WHEN transaction_type = 'BUY' THEN t.fee ELSE - t.fee END))
        -SUM(t.fee))
        - SUM(t.price_per_share * CASE WHEN transaction_type = 'BUY' THEN t.quantity ELSE - t.quantity END))
        / NULLIF(SUM(t.price_per_share * CASE WHEN transaction_type = 'BUY' THEN t.quantity ELSE - t.quantity END),0)*100,2)

    FROM transactions t 
    JOIN stock s ON t.ticker_symbol = s.ticker_symbol
    WHERE t.portfolio_id = p.portfolio_id);

------------------------------------------------------------------------------------
