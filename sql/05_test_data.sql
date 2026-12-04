INSERT INTO users (username, email, city, street, postal_code) VALUES
    ('jonas_j',        'jonukas@gmail.com',  'Jonava',   'Jonavos g. 12',      'LT-55138'), -- id 1: pardavejas
    ('anastazija_ana', 'ana@gmail.com',      'Vilnius',  'Birštono g. 4',      'LT-09120'), -- id 2: pardavejas + pirkėjas
    ('simpsonas23',    'kebabas@gmail.com',  'Kaunas',   'Kalvarijų g. 88',    'LT-44210'), -- id 3: pirkejas
    ('egle_m',         'egle.m@yahoo.com',   'Klaipėda', 'Taikos pr. 31',      'LT-91233'), -- id 4: pirkejas
    ('tomas_k',        'tomas.k@gmail.com',  'Šiauliai', 'Vilniaus g. 150',    'LT-76285'); -- id 5: tik narso

INSERT INTO categories (name) VALUES
    ('Electronics'),     -- id 1
    ('Clothing'),        -- id 2
    ('Books & Media'),   -- id 3
    ('Sports');          -- id 4 bus tuscia

INSERT INTO shipping_methods (name, price) VALUES
    ('LP Express parcel machine', 2.99),   -- id 1
    ('Omniva parcel machine',     3.49),   -- id 2
    ('Pickup in person',          0.00);   -- id 3

INSERT INTO items (seller_id, category_id, title, price, status, condition, reserved_by) VALUES
    (1, 1, 'iPhone 12 128GB',              350.00, 'sold',      'good',     NULL),      -- id 1
    (1, 1, 'Sony WH-1000XM4 headphones',   150.00, 'sold',      'like-new', NULL),      -- id 2
    (1, 3, 'Clean Code - Robert C. Martin', 20.00, 'sold',      'good',     NULL),      -- id 3
    (2, 2, 'Levi''s 501 jeans',             35.00, 'sold',      'good',     NULL),      -- id 4
    (2, 2, 'Zara winter jacket',            45.00, 'available', 'new',      NULL),      -- id 5
    (2, 3, 'Harry Potter book set',         60.00, 'reserved',  'fair',     4),         -- id 6
    (2, 1, 'Kindle Paperwhite',             70.00, 'available', 'like-new', NULL),      -- id 7
    (2, 3, 'How to bake a pie',             10.00, 'sold',      'like-new', NULL);      -- id 8

INSERT INTO item_images (item_id, image_url) VALUES
    (1, 'https://img.example.com/items/1_front.jpg'),
    (1, 'https://img.example.com/items/1_back.jpg'),
    (1, 'https://img.example.com/items/1_box.jpg'),     -- item 1 turi 3 nuotraukas
    (2, 'https://img.example.com/items/2_main.jpg'),
    (4, 'https://img.example.com/items/4_front.jpg'),
    (4, 'https://img.example.com/items/4_label.jpg'),
    (5, 'https://img.example.com/items/5_main.jpg');

INSERT INTO favorites (user_id, item_id) VALUES
    (3, 5),   -- simpsonas23 -> Zara jacket
    (4, 7),   -- egle_m      -> Kindle
    (5, 1),   -- tomas_k     -> iPhone (jau parduotas)
    (5, 6);   -- tomas_k     -> Harry Potter

INSERT INTO orders (buyer_id, shipping_method_id, created_at, total_amount) VALUES
    (3, 1, '2026-11-20 14:30', 492.99),   -- id 1: 340.00 + 150.00 + 2.99
    (4, 2, '2026-11-22 09:15',  38.49),   -- id 2: 35.00 + 3.49
    (2, 3, '2026-11-25 18:00',  18.00),   -- id 3: 18.00 + 0.00
    (4, 1, '2026-11-25 21:00', 12.99);    -- id 4: 10.00 + 2.99

INSERT INTO order_items (order_id, item_id, sold_price) VALUES
    (1, 1, 340.00),   -- iPhone nusiderejo
    (1, 2, 150.00),   -- užsakymas 1 turi 2 prekes
    (2, 4,  35.00),
    (3, 3,  18.00),   -- ana perka iš jono
    (4, 8,  10.00);

INSERT INTO reviews (order_id, rating, comment) VALUES
    (1, 5, 'Fast shipping, everything as described'),
    (2, 4, 'Good jeans, color slightly different than in photos');

REFRESH MATERIALIZED VIEW mv_category_stats;