-- Allergies are health data, so we need the user's permission and have to be able to show when it was given.
-- Allergies from before this stay: removing them without telling the user could be dangerous. The next time the user
-- saves their taste, the app asks for permission.
ALTER TABLE user_tastes ADD COLUMN allergy_consent_at TIMESTAMPTZ;
