--liquibase formatted sql

--changeset sdmserg:004
CREATE INDEX idx_friendships_first_user_id
    ON friendships (first_user_id);

CREATE INDEX idx_friendships_second_user_id
    ON friendships (second_user_id);

--rollback DROP INDEX idx_friendships_second_user_id;
--rollback DROP INDEX idx_friendships_first_user_id;