CREATE TABLE orders
(
    id           UUID PRIMARY KEY,
    customer_id  UUID           NOT NULL,
    status       VARCHAR(50)    NOT NULL,
    total_amount NUMERIC(19, 2) NOT NULL
);

CREATE TABLE order_items
(
    id         UUID PRIMARY KEY,
    order_id   UUID           NOT NULL,
    product_id UUID           NOT NULL,
    quantity   INTEGER        NOT NULL,
    unit_price NUMERIC(19, 2) NOT NULL,
    subtotal   NUMERIC(19, 2) NOT NULL,

    CONSTRAINT fk_order_items_order
        FOREIGN KEY (order_id)
            REFERENCES orders (id)
            ON DELETE CASCADE,

    CONSTRAINT chk_order_items_quantity_positive
        CHECK (quantity > 0),

    CONSTRAINT chk_order_items_unit_price_non_negative
        CHECK (unit_price >= 0),

    CONSTRAINT chk_order_items_subtotal_non_negative
        CHECK (subtotal >= 0)
);