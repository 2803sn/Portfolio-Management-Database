CREATE INDEX idx_portfolio_user ON portfolio(user_id);
CREATE INDEX idx_transaction_portfolio ON transactions(portfolio_id);
CREATE INDEX idx_transaction_stock ON transactions(ticker_symbol);
CREATE INDEX idx_stock_sector ON stock(sector_id);
CREATE INDEX idx_transaction_date ON transactions(transaction_date); 
CREATE INDEX idx_investment_goal_value ON investment_goal(target_value);
