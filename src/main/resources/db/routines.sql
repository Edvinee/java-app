-- Trigger: On bill generation, insert notification message (email sent by app scheduler)
CREATE OR REPLACE FUNCTION notify_on_bill_insert()
RETURNS TRIGGER AS $$
DECLARE
    v_customer_name VARCHAR;
BEGIN
    SELECT full_names INTO v_customer_name FROM customers WHERE id = NEW.customer_id;

    INSERT INTO notifications (customer_id, bill_id, message, created_at, email_sent)
    VALUES (
        NEW.customer_id,
        NEW.id,
        'Dear ' || v_customer_name || ', Your ' || NEW.billing_month || '/' || NEW.billing_year ||
        ' utility bill of ' || NEW.total_amount || ' FRW has been successfully processed.',
        NOW(),
        false
    );
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

DROP TRIGGER IF EXISTS trg_bill_notification ON bills;
CREATE TRIGGER trg_bill_notification
    AFTER INSERT ON bills
    FOR EACH ROW
    EXECUTE FUNCTION notify_on_bill_insert();

-- Stored Procedure: Process payment with cursor; notify on full payment
CREATE OR REPLACE PROCEDURE process_payment(
    p_bill_id BIGINT,
    p_amount NUMERIC,
    p_method VARCHAR,
    p_payment_date TIMESTAMP
)
LANGUAGE plpgsql
AS $$
DECLARE
    v_balance NUMERIC;
    v_customer_id BIGINT;
    v_customer_name VARCHAR;
    v_month INT;
    v_year INT;
    v_total NUMERIC;
    v_new_paid NUMERIC;
    cur_bill CURSOR FOR
        SELECT outstanding_balance, customer_id, billing_month, billing_year, total_amount, amount_paid
        FROM bills WHERE id = p_bill_id FOR UPDATE;
    rec RECORD;
BEGIN
    OPEN cur_bill;
    FETCH cur_bill INTO rec;
    IF NOT FOUND THEN
        RAISE EXCEPTION 'Bill not found: %', p_bill_id;
    END IF;
    CLOSE cur_bill;

    v_balance := rec.outstanding_balance;
    v_customer_id := rec.customer_id;
    v_month := rec.billing_month;
    v_year := rec.billing_year;
    v_total := rec.total_amount;

    INSERT INTO payments (bill_id, amount_paid, payment_method, payment_date)
    VALUES (p_bill_id, p_amount, p_method, p_payment_date);

    v_balance := v_balance - p_amount;
    v_new_paid := rec.amount_paid + p_amount;

    IF v_balance <= 0 THEN
        UPDATE bills
        SET amount_paid = v_total,
            outstanding_balance = 0,
            status = 'PAID'
        WHERE id = p_bill_id;

        SELECT full_names INTO v_customer_name FROM customers WHERE id = v_customer_id;

        INSERT INTO notifications (customer_id, bill_id, message, created_at, email_sent)
        VALUES (
            v_customer_id,
            p_bill_id,
            'Dear ' || v_customer_name || ', Your ' || v_month || '/' || v_year ||
            ' utility bill of ' || v_total || ' FRW has been successfully processed.',
            NOW(),
            false
        );
    ELSE
        UPDATE bills
        SET amount_paid = v_new_paid,
            outstanding_balance = v_balance
        WHERE id = p_bill_id;
    END IF;
END;
$$;

-- Add email_sent column if upgrading existing database
ALTER TABLE notifications ADD COLUMN IF NOT EXISTS email_sent BOOLEAN NOT NULL DEFAULT false;
