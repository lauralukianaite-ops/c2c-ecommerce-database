CREATE UNIQUE INDEX idx_users_email ON users(email);
CREATE INDEX idx_items_category ON items(category_id);