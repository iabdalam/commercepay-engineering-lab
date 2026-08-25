CREATE TABLE products
(
    id    UUID PRIMARY KEY,
    name  VARCHAR(150)   NOT NULL,
    price NUMERIC(19, 2) NOT NULL,

    CONSTRAINT chk_products_price_non_negative
        CHECK (price >= 0)
);