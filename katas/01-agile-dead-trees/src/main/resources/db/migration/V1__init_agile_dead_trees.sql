CREATE SCHEMA IF NOT EXISTS authoring;

CREATE TABLE authoring.chapters (
    id UUID PRIMARY KEY,
    book_id UUID NOT NULL,
    chapter_number INT NOT NULL,
    title VARCHAR(255) NOT NULL,
    content TEXT NOT NULL,
    status VARCHAR(32) NOT NULL,
    version_number INT NOT NULL
);

CREATE TABLE authoring.chapter_snapshots (
    id UUID PRIMARY KEY,
    chapter_id UUID NOT NULL REFERENCES authoring.chapters(id) ON DELETE CASCADE,
    version_number INT NOT NULL,
    title VARCHAR(255) NOT NULL,
    content TEXT NOT NULL,
    status VARCHAR(32) NOT NULL,
    published_at TIMESTAMPTZ NOT NULL
);

CREATE SCHEMA IF NOT EXISTS beta;

CREATE TABLE beta.subscribers (
    book_id UUID NOT NULL,
    customer_id VARCHAR(128) NOT NULL,
    subscribed_at TIMESTAMPTZ NOT NULL,
    PRIMARY KEY (book_id, customer_id)
);

CREATE TABLE beta.outbox_events (
    id UUID PRIMARY KEY,
    book_id UUID NOT NULL,
    chapter_id UUID NOT NULL,
    version_number INT NOT NULL,
    title VARCHAR(255) NOT NULL,
    status VARCHAR(32) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    dispatched_at TIMESTAMPTZ
);

CREATE TABLE beta.deliveries (
    event_id UUID NOT NULL,
    subscriber_id VARCHAR(128) NOT NULL,
    book_id UUID NOT NULL,
    chapter_id UUID NOT NULL,
    version_number INT NOT NULL,
    delivered_at TIMESTAMPTZ NOT NULL,
    PRIMARY KEY (event_id, subscriber_id)
);

CREATE SCHEMA IF NOT EXISTS catalog;

CREATE TABLE catalog.books (
    id UUID PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    author_name VARCHAR(255) NOT NULL,
    price_cents BIGINT NOT NULL,
    beta_enabled BOOLEAN NOT NULL
);

CREATE TABLE catalog.orders (
    id UUID PRIMARY KEY,
    book_id UUID NOT NULL REFERENCES catalog.books(id),
    customer_id VARCHAR(128) NOT NULL,
    format VARCHAR(32) NOT NULL,
    amount_cents BIGINT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL
);
