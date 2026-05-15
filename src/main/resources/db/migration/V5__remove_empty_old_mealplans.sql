DELETE FROM mealplans mp
WHERE mp.created_at < TIMESTAMP '2026-05-13 00:00:00'
  AND NOT EXISTS (
    SELECT 1
    FROM mealplan_detailed_recipes mdr
    WHERE mdr.meal_plan_id = mp.id
    );