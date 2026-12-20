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


CREATE OR REPLACE FUNCTION check_item_status_and_if_available_change_to_sold()
RETURNS TRIGGER AS $$
DECLARE
    v_status VARCHAR(20);
    v_reserved_by INT;
    v_buyer_id INT;
BEGIN
    SELECT status, reserved_by INTO v_status, v_reserved_by
    FROM items
    WHERE item_id = NEW.item_id;

    SELECT buyer_id INTO v_buyer_id
    FROM orders
    WHERE order_id = NEW.order_id;

    IF v_status = 'sold' THEN
        RAISE EXCEPTION 'Item % is already sold', NEW.item_id;
    END IF;

    IF v_status = 'reserved' AND v_reserved_by <> v_buyer_id THEN
        RAISE EXCEPTION 'Item % reserved for another user', NEW.item_id;
    END IF;

    UPDATE items
    SET status = 'sold', reserved_by = NULL
    WHERE item_id = NEW.item_id;

    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_cannot_buy_already_sold_item
BEFORE INSERT ON order_items
FOR EACH ROW
EXECUTE FUNCTION check_item_status_and_if_available_change_to_sold();


CREATE OR REPLACE FUNCTION prevent_item_change_in_order()
RETURNS TRIGGER AS $$
BEGIN
    IF NEW.item_id <> OLD.item_id OR NEW.order_id <> OLD.order_id THEN
        RAISE EXCEPTION 'Items in an existing order cannot be moved or replaced (item %, order %)',
            OLD.item_id, OLD.order_id;
    END IF;
    
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_no_item_change
BEFORE UPDATE OF item_id, order_id ON order_items
FOR EACH ROW
EXECUTE FUNCTION prevent_item_change_in_order();


CREATE OR REPLACE FUNCTION set_sold_price ()
RETURNS TRIGGER AS $$
DECLARE
    v_price NUMERIC(10,2);
BEGIN
    SELECT price INTO v_price
    FROM items
    WHERE item_id = NEW.item_id;

    IF NOT FOUND THEN 
        RAISE EXCEPTION 'Item % not found', NEW.item_id;
    END IF;

    IF NEW.sold_price IS NULL THEN
        NEW.sold_price = v_price;
    END IF;

    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_set_sold_price
BEFORE INSERT ON order_items
FOR EACH ROW
EXECUTE FUNCTION set_sold_price();


CREATE OR REPLACE FUNCTION update_order_total ()
RETURNS TRIGGER AS $$
DECLARE
    v_order_id INT;
BEGIN
    IF TG_OP = 'DELETE' THEN
        v_order_id := OLD.order_id;
    ELSE
        v_order_id := NEW.order_id;
    END IF;

    UPDATE orders
    SET total_amount =
          COALESCE((SELECT SUM(sold_price) FROM order_items WHERE order_id = v_order_id), 0)
        + (SELECT price FROM shipping_methods s WHERE s.shipping_method_id = orders.shipping_method_id)
    WHERE order_id = v_order_id;

    RETURN NULL;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_update_order_total
AFTER INSERT OR DELETE OR UPDATE OF sold_price ON order_items
FOR EACH ROW
EXECUTE FUNCTION update_order_total();


CREATE OR REPLACE FUNCTION check_single_seller_per_order()
RETURNS TRIGGER AS $$
DECLARE
    v_new_seller INT;
BEGIN
    -- naujos prekės pardavėjas
    SELECT seller_id INTO v_new_seller
    FROM items
    WHERE item_id = NEW.item_id;

    -- ar užsakyme jau yra kito pardavėjo prekė
    IF EXISTS (
        SELECT 1
        FROM order_items oi
        JOIN items i ON i.item_id = oi.item_id
        WHERE oi.order_id = NEW.order_id
          AND i.seller_id <> v_new_seller
    ) THEN
        RAISE EXCEPTION 'Order % already contains items from another seller', NEW.order_id;
    END IF;

    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_single_seller_per_order
BEFORE INSERT ON order_items
FOR EACH ROW
EXECUTE FUNCTION check_single_seller_per_order();