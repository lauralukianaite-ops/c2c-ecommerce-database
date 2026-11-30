CREATE OR REPLACE FUNCTION check_user_does_not_buy_from_themselves()
RETURNS TRIGGER AS $$
DECLARE
    v_seller_id INT;
    v_buyer_id INT;
BEGIN
    SELECT seller_id INTO v_seller_id
    FROM items
    WHERE item_id = NEW.item_id;

    SELECT buyer_id INTO v_buyer_id
    FROM orders
    WHERE order_id = NEW.order_id;

    IF v_seller_id = v_buyer_id THEN
        RAISE EXCEPTION 'User % cannot buy their own item %', v_buyer_id, NEW.item_id;
    END IF;

    RETURN NEW;
END;
$$ LANGUAGE plpgsql;


CREATE TRIGGER trg_no_self_purchase
BEFORE INSERT OR UPDATE ON order_items
FOR EACH ROW
EXECUTE FUNCTION check_user_does_not_buy_from_themselves();