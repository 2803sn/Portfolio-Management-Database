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
    total_value NUMERIC DEFAULT 0,
    percent_return NUMERIC DEFAULT 0,
    FOREIGN KEY (user_id) REFERENCES users ON DELETE CASCADE
); --use create view to display expected portfolio value 


CREATE TABLE transactions(
    transaction_id VARCHAR(50) PRIMARY KEY,
    portfolio_id VARCHAR(50) NOT NULL,
    user_id VARCHAR(50) NOT NULL,
    ticker_symbol VARCHAR(10) NOT NULL,
    transaction_type VARCHAR(10) CHECK(transaction_type IN ('BUY', 'SELL')),
    quantity INTEGER NOT NULL CHECK (quantity > 0),
    price_per_share INTEGER CHECK (price_per_share >=0) NOT NULL,
    fee INTEGER DEFAULT 0 CHECK (fee >=0),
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

COPY users (
	user_id,
	password,
	email,
    first_name,
    last_name)
FROM '/Users/sarahnguy/cs166/finalProject/user_info.txt'
WITH DELIMITER ',';

COPY sector (
	sector_id,
	sector_name,
	description)
FROM '/Users/sarahnguy/cs166/finalProject/sector.txt'
WITH DELIMITER ';';

COPY stock (
	ticker_symbol,
	company_name,
	current_price,
    closing_price,
    sector_id)
FROM '/Users/sarahnguy/cs166/finalProject/stocks.txt'
WITH DELIMITER ',';

COPY portfolio (
	portfolio_id,
	user_id,
	portfolio_name,
    description,
    total_value,
    percent_return)
FROM '/Users/sarahnguy/cs166/finalProject/portfolio.txt'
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
FROM '/Users/sarahnguy/cs166/finalProject/transaction.txt'
WITH DELIMITER ',';

COPY investment_goal(
   user_id,
   first_name,
   last_name,
   total_value,
   target_value)
FROM '/Users/sarahnguy/cs166/finalProject/investment_goal.txt'
WITH DELIMITER ',';
