-- Which amounts a user sees. The recipes keep both.
ALTER TABLE users ADD COLUMN units VARCHAR(255) NOT NULL DEFAULT 'METRIC';

-- Empty for recipes saved before this version: MetricAmountsBackfill fills them in once
ALTER TABLE recipe_ingredient ADD COLUMN metric_amount VARCHAR(255);
ALTER TABLE recipe_ingredient ADD COLUMN metric_unit VARCHAR(255);

-- A recipe can need the same ingredient twice, such as 1/4 cup and 2 tablespoons of sugar
ALTER TABLE recipe_ingredient DROP CONSTRAINT uq_recipe_ingredient_recipe_ingredient;
