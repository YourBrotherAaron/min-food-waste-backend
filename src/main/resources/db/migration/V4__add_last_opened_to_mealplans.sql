ALTER TABLE mealplans
    ADD COLUMN last_opened TIMESTAMP;

UPDATE mealplans
SET last_opened = created_at
WHERE last_opened IS NULL;

ALTER TABLE mealplans
    ALTER COLUMN last_opened SET NOT NULL;