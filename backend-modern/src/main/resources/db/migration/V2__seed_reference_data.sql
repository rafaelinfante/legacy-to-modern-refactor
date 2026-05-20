insert into category (name) values ('Books'), ('Electronics'), ('Home & Kitchen');

insert into customer (email, full_name, created_at) values
    ('alice@example.com', 'Alice Martin', CURRENT_TIMESTAMP),
    ('bob@example.com', 'Bob Lawson', CURRENT_TIMESTAMP);

insert into product (sku, name, description, price_cents, stock_quantity, active, category_id, created_at, version) values
    ('BOOK-CLEAN-ARCH', 'Clean Architecture', 'A craftsman''s guide to software structure and design', 3999, 40, 'Y', 1, CURRENT_TIMESTAMP, 0),
    ('ELEC-USB-CHARGER', 'USB-C Fast Charger 65W', 'Compact GaN charger with two ports', 1999, 3, 'Y', 2, CURRENT_TIMESTAMP, 0),
    ('HOME-CERAMIC-MUG', 'Ceramic Mug 350ml', 'Matte-glaze stoneware mug', 1299, 0, 'Y', 3, CURRENT_TIMESTAMP, 0);
