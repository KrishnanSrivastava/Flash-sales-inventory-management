-- database/indexes.sql

-- High-concurrency environments require highly optimized reads.
-- These indexes support the exact JPA repository queries we built in Phase 10.

-- 1. Fast Auth Lookups
CREATE INDEX idx_users_username ON users(username);

-- 2. Fast Order Lookups (for Idempotency miss-checks and User Dashboards)
CREATE INDEX idx_orders_user_id ON orders(user_id);
CREATE INDEX idx_orders_idempotency_key ON orders(idempotency_key);

-- 3. Fast Payment Lookups (for Webhook callbacks)
CREATE INDEX idx_payments_order_id ON payments(order_id);
CREATE INDEX idx_payments_transaction_id ON payments(transaction_id);

-- 4. Product Catalog Fetching
CREATE INDEX idx_products_active ON products(active);