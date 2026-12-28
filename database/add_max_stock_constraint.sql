-- FaunaCare 360 Migration Script
-- Enforce Maximum Medicine Stock Capacity Limit (<= 200 units)

-- 1. Clamp any existing stock greater than 200 before applying constraint
UPDATE medicines 
SET current_stock = 200.00 
WHERE current_stock > 200.00;

-- 2. Add CHECK constraint on medicines table
ALTER TABLE medicines 
    DROP CONSTRAINT IF EXISTS chk_medicines_max_stock;

ALTER TABLE medicines 
    ADD CONSTRAINT chk_medicines_max_stock 
    CHECK (current_stock >= 0 AND current_stock <= 200);

-- 3. Add CHECK constraint on inventory_transactions table
ALTER TABLE inventory_transactions 
    DROP CONSTRAINT IF EXISTS chk_inventory_tx_max_stock;

ALTER TABLE inventory_transactions 
    ADD CONSTRAINT chk_inventory_tx_max_stock 
    CHECK (resulting_balance >= 0 AND resulting_balance <= 200);

-- Verification Query:
-- SELECT medicine_id, name, current_stock FROM medicines;
