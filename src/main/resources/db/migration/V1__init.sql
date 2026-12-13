-- Initial schema: user accounts and per-user workout data.

CREATE TABLE users (
    id uuid NOT NULL,
    username varchar(32) NOT NULL,
    password varchar(255) NOT NULL,
    updated timestamp(6) with time zone NOT NULL,
    created timestamp(6) with time zone NOT NULL,
    CONSTRAINT users_pkey PRIMARY KEY (id),
    CONSTRAINT uk_users_username UNIQUE (username)
);

CREATE TABLE persistent_logins (
    series varchar(64) NOT NULL,
    username varchar(320) NOT NULL,
    token varchar(64) NOT NULL,
    last_used timestamp(6) with time zone NOT NULL,
    CONSTRAINT persistent_logins_pkey PRIMARY KEY (series)
);

CREATE TABLE target_muscles (
    id uuid NOT NULL,
    title varchar(200) NOT NULL,
    owner_id uuid NOT NULL,
    updated timestamp(6) with time zone NOT NULL,
    created timestamp(6) with time zone NOT NULL,
    CONSTRAINT target_muscles_pkey PRIMARY KEY (id),
    CONSTRAINT fk_target_muscles_owner FOREIGN KEY (owner_id) REFERENCES users (id)
);

CREATE TABLE workout_types (
    id uuid NOT NULL,
    title varchar(200) NOT NULL,
    owner_id uuid NOT NULL,
    updated timestamp(6) with time zone NOT NULL,
    created timestamp(6) with time zone NOT NULL,
    CONSTRAINT workout_types_pkey PRIMARY KEY (id),
    CONSTRAINT fk_workout_types_owner FOREIGN KEY (owner_id) REFERENCES users (id)
);

CREATE TABLE workouts (
    id uuid NOT NULL,
    date_time timestamp(6) with time zone NOT NULL,
    workout_type_id uuid NOT NULL,
    owner_id uuid NOT NULL,
    updated timestamp(6) with time zone NOT NULL,
    created timestamp(6) with time zone NOT NULL,
    CONSTRAINT workouts_pkey PRIMARY KEY (id),
    CONSTRAINT fk_workouts_workout_type FOREIGN KEY (workout_type_id) REFERENCES workout_types (id),
    CONSTRAINT fk_workouts_owner FOREIGN KEY (owner_id) REFERENCES users (id)
);

CREATE TABLE exercises (
    id uuid NOT NULL,
    title varchar(200) NOT NULL,
    target_muscle_id uuid NOT NULL,
    owner_id uuid NOT NULL,
    updated timestamp(6) with time zone NOT NULL,
    created timestamp(6) with time zone NOT NULL,
    CONSTRAINT exercises_pkey PRIMARY KEY (id),
    CONSTRAINT fk_exercises_target_muscle FOREIGN KEY (target_muscle_id) REFERENCES target_muscles (id),
    CONSTRAINT fk_exercises_owner FOREIGN KEY (owner_id) REFERENCES users (id)
);

CREATE TABLE working_sets (
    id uuid NOT NULL,
    repetitions integer NOT NULL,
    weight_kg double precision NOT NULL,
    workout_id uuid NOT NULL,
    exercise_id uuid NOT NULL,
    owner_id uuid NOT NULL,
    updated timestamp(6) with time zone NOT NULL,
    created timestamp(6) with time zone NOT NULL,
    CONSTRAINT working_sets_pkey PRIMARY KEY (id),
    CONSTRAINT fk_working_sets_workout FOREIGN KEY (workout_id) REFERENCES workouts (id),
    CONSTRAINT fk_working_sets_exercise FOREIGN KEY (exercise_id) REFERENCES exercises (id),
    CONSTRAINT fk_working_sets_owner FOREIGN KEY (owner_id) REFERENCES users (id)
);
