CREATE TABLE users (
    user_id             INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    username            VARCHAR(50) NOT NULL UNIQUE,
    email               VARCHAR(100) NOT NULL,
    registration_date   DATE NOT NULL DEFAULT CURRENT_DATE,
    city                VARCHAR(50) NOT NULL,
    street              VARCHAR(100) NOT NULL,
    postal_code         VARCHAR(12) NOT NULL,
    CONSTRAINT chk_user_email CHECK (email LIKE '%_@__%.__%')
);

CREATE TABLE categories (
    category_id         INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name                VARCHAR(50) NOT NULL UNIQUE
);

CREATE TABLE shipping_methods (
    shipping_method_id  INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name                VARCHAR(50) NOT NULL,
    price               NUMERIC(10,2) NOT NULL,
    CONSTRAINT chk_shipping_price CHECK (price >= 0)
);

CREATE TABLE items (
    item_id             INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    seller_id           INT NOT NULL REFERENCES users(user_id) ON DELETE CASCADE ON UPDATE RESTRICT,
    category_id         INT NOT NULL REFERENCES categories(category_id) ON DELETE RESTRICT ON UPDATE RESTRICT,
    title               VARCHAR(50) NOT NULL,
    price               NUMERIC(10,2) NOT NULL,
    status              VARCHAR(20) NOT NULL DEFAULT 'available',
    condition           VARCHAR(20) NOT NULL,
    reserved_by         INT REFERENCES users(user_id) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT chk_item_price CHECK (price > 0),
    CONSTRAINT chk_item_status CHECK (status IN ('available','reserved','sold')),
    CONSTRAINT chk_item_condition CHECK (condition IN ('new','like-new','good','fair')),
    CONSTRAINT chk_reserved_consistency CHECK ((status = 'reserved') = (reserved_by IS NOT NULL)),
    CONSTRAINT chk_not_reserved_by_seller CHECK (reserved_by <> seller_id)
);

CREATE TABLE item_images (
    image_id            INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    item_id             INT NOT NULL REFERENCES items(item_id) ON DELETE CASCADE ON UPDATE RESTRICT,
    image_url           VARCHAR(255) NOT NULL
);

CREATE TABLE favorites (
    user_id             INT NOT NULL REFERENCES users(user_id) ON DELETE CASCADE ON UPDATE RESTRICT,
    item_id             INT NOT NULL REFERENCES items(item_id) ON DELETE CASCADE ON UPDATE RESTRICT,
    added_at            TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (user_id, item_id)
);

CREATE TABLE orders (
    order_id            INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    buyer_id            INT NOT NULL REFERENCES users(user_id) ON DELETE RESTRICT,
    shipping_method_id  INT NOT NULL REFERENCES shipping_methods(shipping_method_id) ON DELETE RESTRICT ON UPDATE RESTRICT,
    created_at          TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    total_amount        NUMERIC(10,2) NOT NULL DEFAULT 0 ,
    CONSTRAINT chk_total_amount CHECK (total_amount >= 0)
);

CREATE TABLE order_items (
    order_id            INT NOT NULL REFERENCES orders(order_id) ON DELETE CASCADE ON UPDATE RESTRICT,
    item_id             INT NOT NULL UNIQUE REFERENCES items(item_id) ON DELETE RESTRICT ON UPDATE RESTRICT,
    sold_price          NUMERIC(10,2) NOT NULL,
    PRIMARY KEY (order_id, item_id),
    CONSTRAINT chk_sold_price CHECK (sold_price > 0)
);

CREATE TABLE reviews (
    review_id           INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    order_id            INT NOT NULL UNIQUE REFERENCES orders(order_id) ON DELETE CASCADE ON UPDATE RESTRICT,
    rating              INT NOT NULL,
    comment             TEXT,
    CONSTRAINT chk_rating CHECK (rating BETWEEN 1 AND 5)
);