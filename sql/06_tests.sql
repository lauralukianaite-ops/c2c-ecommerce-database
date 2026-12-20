-- CHECK testai (visi turi grąžinti ERROR)

-- email be @
INSERT INTO users (username, email, city, street, postal_code)
VALUES ('blogas_pastas_1', 'jonas_be_etos.com', 'Vilnius', 'Gatvė 1', 'LT-01100');

-- per trumpas domenas
INSERT INTO users (username, email, city, street, postal_code)
VALUES ('blogas_pastas_2', 'jonas@d.lt', 'Vilnius', 'Gatvė 1', 'LT-01100');

-- email be taško po @
INSERT INTO users (username, email, city, street, postal_code)
VALUES ('blogas_pastas_3', 'jonas@com', 'Vilnius', 'Gatvė 1', 'LT-01100');

-- neigiama pristatymo kaina
INSERT INTO shipping_methods (name, price) VALUES ('Neigiamas siuntimas', -2.30);

-- prekės kaina 0
INSERT INTO items (seller_id, category_id, title, price, status, condition)
VALUES (1, 1, 'Nemokamas dviratis', 0.00, 'available', 'good');

-- neleistina būsena
INSERT INTO items (seller_id, category_id, title, price, status, condition)
VALUES (1, 1, 'Test', 25.00, 'stolen', 'new');

-- neleistina būklė
INSERT INTO items (seller_id, category_id, title, price, status, condition)
VALUES (1, 1, 'Test', 25.00, 'available', 'so so bad');

-- prekė užrezervuota, bet nėra userio, kuris tą prekę užrezervavo
INSERT INTO items (seller_id, category_id, title, price, status, condition, reserved_by)
VALUES (1, 1, 'Test', 25.00, 'reserved', 'new', NULL);

-- prekės būsena available, bet yra useris, kuris tą prekę užrezervavo
INSERT INTO items (seller_id, category_id, title, price, status, condition, reserved_by)
VALUES (1, 1, 'Test', 25.00, 'available', 'new', 4);

-- prekė užrezervuota jos pardavėjui
INSERT INTO items (seller_id, category_id, title, price, status, condition, reserved_by)
VALUES (1, 1, 'Test', 25.00, 'reserved', 'new', 1);

-- neigiama užsakymo suma
INSERT INTO orders (buyer_id, shipping_method_id, created_at, total_amount)
VALUES (1, 2, '2026-11-20 14:30', -1.00);

-- pardavimo kaina 0
INSERT INTO order_items (order_id, item_id, sold_price) VALUES (4, 5, 0.00);

-- reitingas už ribų (6 ir 0)
INSERT INTO reviews (order_id, rating, comment) VALUES (4, 6, 'Per gerai');
INSERT INTO reviews (order_id, rating, comment) VALUES (4, 0, 'Per blogai');


-- UNIQUE testai

-- username jau užimtas
INSERT INTO users (username, email, city, street, postal_code)
VALUES ('jonas_j', 'naujas@gmail.com', 'Vilnius', 'Gatvė 1', 'LT-01100');

-- email jau užimtas
INSERT INTO users (username, email, city, street, postal_code)
VALUES ('kazkas', 'jonukas@gmail.com', 'Vilnius', 'Gatvė 1', 'LT-01100');

-- ta pati prekė parduodama antrą kartą
INSERT INTO order_items (order_id, item_id, sold_price)
VALUES (2, 1, 340.00);

-- užsakymui rašomas antras atsiliepimas
INSERT INTO reviews (order_id, rating, comment) 
VALUES (1, 1, 'I changed my mind, this item is the worst thing I ever bought, i need a refund ASAP!!!');


-- FK testai

-- neegzistuojantis pardavėjas
INSERT INTO items (seller_id, category_id, title, price, status, condition) 
VALUES (999, 1, 'kazkas', 2.49, 'available', 'new');

-- trinamas vartotojas, kuris turi užsakymą (orders.buyer_id ON DELETE RESTRICT)
BEGIN;
DELETE FROM users WHERE user_id = 3;
ROLLBACK;

-- trinama kategorija, kurioje yra prekių
BEGIN;
DELETE FROM categories WHERE category_id = 1;
ROLLBACK;


-- DEFAULT, IDENTITY, CASCADE

-- DEFAULT: registration_date neįvedama, DB įrašo šiandienos datą
BEGIN;
INSERT INTO users (username, email, city, street, postal_code) 
VALUES ('naujas', 'naujas@gmail.com', 'Vilnius', 'Gatvė 1', 'LT-01100');     -- be registration_date
SELECT username, registration_date FROM users WHERE username = 'naujas';
ROLLBACK;

-- įterpiamas vartotojas ir jam suteikiamas ID
INSERT INTO users (user_id, username, email, city, street, postal_code)
VALUES (100,'kazkas', 'kebabababas@gmail.com', 'Vilnius', 'Gatvė 1', 'LT-01100');

-- CASCADE: ištrynus prekę, automatiškai dingsta jos nuotraukos ir favorites įrašai
BEGIN;
SELECT * FROM item_images WHERE item_id = 5;
SELECT * FROM favorites   WHERE item_id = 5;
DELETE FROM items WHERE item_id = 5;
SELECT * FROM item_images WHERE item_id = 5;
SELECT * FROM favorites   WHERE item_id = 5;
ROLLBACK;


-- Trigeriu testai

-- pardavėjas perka savo prekę
INSERT INTO order_items (order_id, item_id, sold_price)
VALUES (3, 5, 75.00);

-- kitas vartotojas perka prekę
BEGIN;
INSERT INTO order_items (order_id, item_id, sold_price)
VALUES (1, 5, 75.00);
ROLLBACK;

-- zmogus perka preke, kuri yra rezervuota kito zmogaus
INSERT INTO order_items (order_id, item_id, sold_price)
VALUES (1, 6, 75.00);

-- bandoma pakeisti prekes id
BEGIN;
UPDATE order_items
SET item_id = 7
WHERE order_id = 4;
ROLLBACK;

-- bandoma perkelti prekę į kitą užsakymą
UPDATE order_items
SET order_id = 3
WHERE item_id = 4;

-- zmogus perka prekę, kuri yra jo paties rezervuota
BEGIN;
SELECT item_id, status, reserved_by
FROM items
WHERE item_id = 6;
INSERT INTO order_items (order_id, item_id, sold_price)
VALUES (2, 6, 75.00);
SELECT item_id, status, reserved_by
FROM items
WHERE item_id = 6;
ROLLBACK;

-- zmogus perka prekę, kuri niekieno nerezervuota
BEGIN;
SELECT item_id, status, reserved_by
FROM items
WHERE item_id = 7;
INSERT INTO order_items (order_id, item_id, sold_price)
VALUES (2, 7, 75.00);
SELECT item_id, status, reserved_by
FROM items
WHERE item_id = 7;
ROLLBACK;

-- user_id generuojamas automatiškai (GENERATED ALWAYS), todėl jo pakeisti negalima
-- (tikimasi: column "user_id" can only be updated to DEFAULT)
BEGIN;
UPDATE users
SET user_id = 7
WHERE user_id = 1;
ROLLBACK;

-- kiekvienas atsiliepimas skaičiuojamas vieną kartą:
-- užsakyme 2 bus dvi anos prekės, bet jo atsiliepimas turi būti suskaičiuotas tik kartą
-- tikimasi: total_reviews = 1, average_rating = 4.00
BEGIN;
INSERT INTO order_items (order_id, item_id) 
VALUES (2, 7);
SELECT * FROM v_seller_ratings WHERE user_id = 2;
ROLLBACK;

-- set_sold_price: į užsakymą įdedama prekė be kainos, kaina paimama iš items (tikimasi 70.00)
BEGIN;
INSERT INTO order_items (order_id, item_id)
VALUES (1, 7);
SELECT * FROM order_items WHERE item_id = 7;
ROLLBACK;

-- set_sold_price: neegzistuojanti prekė (tikimasi: Item 999 not found)
INSERT INTO order_items (order_id, item_id) VALUES (1, 999);

-- update_order_total: sukuriamas naujas užsakymas, total_amount = prekės kaina + pristatymas (tikimasi 72.99)
BEGIN;
INSERT INTO orders (buyer_id, shipping_method_id)
VALUES (3, 1);
INSERT INTO order_items (order_id, item_id)
VALUES ((SELECT MAX(order_id) FROM orders), 7);
SELECT order_id, total_amount FROM orders WHERE order_id = (SELECT MAX(order_id) FROM orders); 
ROLLBACK;

-- update_order_total: iš užsakymo 1 pašalinama viena prekė (tikimasi 342.99 = 340.00 + 2.99)
BEGIN;
DELETE FROM order_items WHERE order_id = 1 AND item_id = 2;
SELECT order_id, total_amount FROM orders WHERE order_id = 1;
ROLLBACK;

-- check_single_seller_per_order: anos prekė dedama į užsakymą su jono prekėmis
-- (tikimasi: Order 1 already contains items from another seller)
INSERT INTO order_items (order_id, item_id) VALUES (1, 5);