--call trigger for transactions
CREATE TRIGGER trg_transactions_change
AFTER INSERT OR UPDATE OR DELETE ON transactions
FOR EACH ROW
EXECUTE FUNCTION fn_apply_transaction_change();


--call trigger for stock price changes
CREATE TRIGGER trg_stock_price_update
AFTER UPDATE OF current_price ON stock
FOR EACH ROW
EXECUTE FUNCTION fn_stock_price_update();

--call trigger for portfolio goal
CREATE TRIGGER trg_portfolio_goal_sync
AFTER INSERT OR UPDATE OF total_value OR DELETE ON portfolio
FOR EACH ROW
EXECUTE FUNCTION fn_portfolio_goal_sync();

--(update) trigger for recalculating user's investment goal
CREATE OR REPLACE FUNCTION fn_recalc_user_goal_total(p_user_id VARCHAR)
RETURNS VOID AS $$
DECLARE
    v_total NUMERIC(14, 2) := 0;
BEGIN
    SELECT COALESCE(SUM(total_value), 0) INTO v_total
    FROM portfolio
    WHERE user_id = p_user_id;


    UPDATE investment_goal
    SET total_value = ROUND(v_total, 2)
    WHERE user_id = p_user_id;
END;
$$ LANGUAGE plpgsql;

--(update) trigger recalculating protfolio total
CREATE OR REPLACE FUNCTION fn_recalc_portfoio_totals(p_pid VARCHAR)
RETURNS VOID AS $$
DECLARE
    v_val NUMERIC(14, 2) := 0;
    v_loss NUMERIC(14, 2) := 0;
    v_uid VARCHAR(50);
    rec RECORD;
BEGIN
    SELECT user_id INTO v_uid
    FROM portfolio
    WHERE portfolio_id = p_pid;
FOR rec IN
        SELECT t.ticker_symbol,
               s.current_price,
               SUM(CASE WHEN t.transaction_type = 'BUY' THEN t.quantity ELSE -t.quantity END) AS net_qty,
               SUM(CASE WHEN t.transaction_type = 'BUY' THEN (t.quantity * t.price_per_share) + t.fee ELSE 0 END) AS buy_cost
        FROM transactions t
        JOIN stock s ON t.ticker_symbol = s.ticker_symbol
        WHERE t.portfolio_id = p_pid
        GROUP BY t.ticker_symbol, s.current_price
    LOOP
        IF rec.net_qty > 0 THEN
            v_val := v_val + (rec.net_qty * rec.current_price);
            IF rec.buy_cost > (rec.net_qty * rec.current_price) THEN
                v_loss := v_loss + (rec.buy_cost - (rec.net_qty * rec.current_price));
            END IF;
        END IF;
    END LOOP;

    UPDATE portfolio
    SET total_value = ROUND(v_val, 2),
        total_loss = ROUND(v_loss, 2)
    WHERE portfolio_id = p_pid;

    IF v_uid IS NOT NULL THEN
        PERFORM fn_recalc_user_goal_total(v_uid);
    END IF;
END;
$$ LANGUAGE plpgsql;


--(delete) trigger for changing transaction
CREATE OR REPLACE FUNCTION fn_apply_transaction_change()
RETURNS TRIGGER AS $$
BEGIN
    IF TG_OP = 'DELETE' THEN
        PERFORM fn_recalc_portfoio_totals(OLD.portfolio_id);
        RETURN OLD;
    ELSE
        PERFORM fn_recalc_portfoio_totals(NEW.portfolio_id);
        RETURN NEW;
    END IF;
END;
$$ LANGUAGE plpgsql;

--(delete) trigger for deleting portfolio
CREATE OR REPLACE FUNCTION fn_portfolio_goal_sync()
RETURNS TRIGGER AS $$
BEGIN
    IF TG_OP = 'DELETE' THEN
        PERFORM fn_recalc_user_goal_total(OLD.user_id);
        RETURN OLD;
    ELSE
        PERFORM fn_recalc_user_goal_total(NEW.user_id);
        RETURN NEW;
    END IF;
END;
$$ LANGUAGE plpgsql;
