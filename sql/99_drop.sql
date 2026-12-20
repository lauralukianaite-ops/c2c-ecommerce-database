DROP TRIGGER IF EXISTS trg_no_self_purchase ON order_items;
DROP TRIGGER IF EXISTS trg_cannot_buy_already_sold_item ON order_items;
DROP TRIGGER IF EXISTS trg_no_item_change ON order_items;
DROP TRIGGER IF EXISTS trg_set_sold_price ON order_items;
DROP TRIGGER IF EXISTS trg_update_order_total ON order_items;
DROP TRIGGER IF EXISTS trg_single_seller_per_order ON order_items;

DROP FUNCTION IF EXISTS check_user_does_not_buy_from_themselves();
DROP FUNCTION IF EXISTS check_item_status_and_if_available_change_to_sold();
DROP FUNCTION IF EXISTS prevent_item_change_in_order();
DROP FUNCTION IF EXISTS set_sold_price();
DROP FUNCTION IF EXISTS update_order_total();
DROP FUNCTION IF EXISTS check_single_seller_per_order();

DROP VIEW IF EXISTS v_active_listings;
DROP VIEW IF EXISTS v_seller_ratings;
DROP MATERIALIZED VIEW IF EXISTS mv_category_stats;

DROP INDEX IF EXISTS idx_users_email;
DROP INDEX IF EXISTS idx_items_category;

DROP TABLE IF EXISTS reviews;
DROP TABLE IF EXISTS order_items;
DROP TABLE IF EXISTS orders;
DROP TABLE IF EXISTS favorites;
DROP TABLE IF EXISTS item_images;
DROP TABLE IF EXISTS items;
DROP TABLE IF EXISTS shipping_methods;
DROP TABLE IF EXISTS categories;
DROP TABLE IF EXISTS users;