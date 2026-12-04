CREATE VIEW v_active_listings AS
SELECT
    i.item_id,
    i.title,
    i.price,
    i.condition,
    i.seller_id,
    c.name AS category_name,
    u.username AS seller_name,
    u.city AS seller_city
FROM items i
JOIN users u ON i.seller_id = u.user_id
JOIN categories c ON i.category_id = c.category_id
WHERE i.status = 'available';


CREATE VIEW v_seller_ratings AS
SELECT
    u.user_id,
    u.username AS seller_username,
    COUNT(sr.review_id) AS total_reviews,
    ROUND(AVG(sr.rating), 2) AS average_rating
FROM users u
JOIN (
    SELECT DISTINCT i.seller_id, r.review_id, r.rating
    FROM items i
    JOIN order_items oi ON i.item_id = oi.item_id
    JOIN reviews r ON oi.order_id = r.order_id
) sr ON u.user_id = sr.seller_id
GROUP BY u.user_id, u.username;


CREATE MATERIALIZED VIEW mv_category_stats AS
SELECT
    c.name AS category_name,
    COUNT(i.item_id) AS item_count,
    ROUND(AVG(i.price),2) AS avg_price
FROM categories c
LEFT JOIN items i ON c.category_id = i.category_id AND i.status = 'available'
GROUP BY c.category_id, category_name;