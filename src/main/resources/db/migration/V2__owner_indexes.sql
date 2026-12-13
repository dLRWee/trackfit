-- Every user-facing query is filtered by owner_id, and remember-me lookups by username.
CREATE INDEX IF NOT EXISTS idx_target_muscles_owner ON target_muscles (owner_id);
CREATE INDEX IF NOT EXISTS idx_workout_types_owner ON workout_types (owner_id);
CREATE INDEX IF NOT EXISTS idx_workouts_owner ON workouts (owner_id);
CREATE INDEX IF NOT EXISTS idx_exercises_owner ON exercises (owner_id);
CREATE INDEX IF NOT EXISTS idx_working_sets_owner ON working_sets (owner_id);
CREATE INDEX IF NOT EXISTS idx_persistent_logins_username ON persistent_logins (username);
