CREATE TABLE users (
    id            UUID PRIMARY KEY,
    username      VARCHAR(64)  NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role          VARCHAR(20)  NOT NULL,
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at    TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE TABLE products (
    id            UUID PRIMARY KEY,
    sku           VARCHAR(64)  NOT NULL UNIQUE,
    description   VARCHAR(255) NOT NULL,
    units_per_box INTEGER      NOT NULL CHECK (units_per_box > 0),
    active        BOOLEAN      NOT NULL DEFAULT TRUE
);

CREATE TABLE lots (
    id               UUID PRIMARY KEY,
    product_id       UUID         NOT NULL REFERENCES products (id),
    lot_code         VARCHAR(64)  NOT NULL,
    expiration_date  DATE         NOT NULL,
    first_inbound_at TIMESTAMPTZ  NOT NULL,
    CONSTRAINT uq_lots_product_lot_exp UNIQUE (product_id, lot_code, expiration_date)
);
CREATE INDEX idx_lots_product_id ON lots (product_id);
CREATE INDEX idx_lots_expiration_date ON lots (expiration_date);

CREATE TABLE lot_balances (
    id       UUID PRIMARY KEY,
    lot_id   UUID    NOT NULL UNIQUE REFERENCES lots (id),
    quantity INTEGER NOT NULL,
    CONSTRAINT chk_lot_balances_quantity_non_negative CHECK (quantity >= 0)
);

CREATE TABLE inventory_movements (
    id            UUID PRIMARY KEY,
    movement_type VARCHAR(32) NOT NULL,
    lot_id        UUID        NOT NULL REFERENCES lots (id),
    quantity      INTEGER     NOT NULL,
    document_type VARCHAR(32) NOT NULL,
    document_id   UUID        NOT NULL,
    user_id       UUID        NOT NULL REFERENCES users (id),
    movement_at   TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
CREATE INDEX idx_inventory_movements_document ON inventory_movements (document_type, document_id);

CREATE TABLE pickings (
    id              UUID PRIMARY KEY,
    document_number VARCHAR(20)  NOT NULL UNIQUE,
    status          VARCHAR(20)  NOT NULL,
    observations    VARCHAR(500),
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    created_by      UUID         NOT NULL REFERENCES users (id),
    confirmed_at    TIMESTAMPTZ,
    confirmed_by    UUID         REFERENCES users (id)
);

CREATE TABLE picking_lines (
    id          UUID PRIMARY KEY,
    picking_id  UUID    NOT NULL REFERENCES pickings (id) ON DELETE CASCADE,
    line_number INTEGER NOT NULL,
    product_id  UUID    NOT NULL REFERENCES products (id),
    quantity    INTEGER NOT NULL CHECK (quantity > 0),
    CONSTRAINT uq_picking_lines_number UNIQUE (picking_id, line_number)
);

CREATE TABLE picking_lot_assignments (
    id               UUID PRIMARY KEY,
    picking_line_id  UUID    NOT NULL REFERENCES picking_lines (id) ON DELETE CASCADE,
    lot_id           UUID    NOT NULL REFERENCES lots (id),
    lot_code         VARCHAR(64) NOT NULL,
    expiration_date  DATE    NOT NULL,
    quantity         INTEGER NOT NULL CHECK (quantity > 0)
);