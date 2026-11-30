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

DROP VIEW IF EXISTS v_active_listings;
DROP VIEW IF EXISTS v_seller_ratings;
DROP MATERIALIZED VIEW IF EXISTS mv_category_stats;