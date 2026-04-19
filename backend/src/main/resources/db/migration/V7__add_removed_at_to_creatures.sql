-- Adds soft-delete support to creatures.
-- NULL  → creature is active (default)
-- NOT NULL → creature has been removed from operations (record preserved)
ALTER TABLE creatures
    ADD COLUMN IF NOT EXISTS removed_at TIMESTAMP WITHOUT TIME ZONE;
