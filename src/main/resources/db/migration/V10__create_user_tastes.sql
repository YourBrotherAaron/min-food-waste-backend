-- What a user likes and can't eat. No row: the user never filled it in.
CREATE TABLE user_tastes (
    user_id              BIGINT PRIMARY KEY,
    cuisines             VARCHAR(255)[] NOT NULL,
    diet                 VARCHAR(255),
    intolerances         VARCHAR(255)[] NOT NULL,
    disliked_ingredients VARCHAR(255)[] NOT NULL,
    CONSTRAINT fk_user_tastes_user
        FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);
