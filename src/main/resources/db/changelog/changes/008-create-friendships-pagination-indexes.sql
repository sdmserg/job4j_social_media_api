--liquibase formatted sql

--changeset sdmserg:008
CREATE INDEX idx_friendships_first_user_created_id
    ON friendships(first_user_id, created_at DESC, id DESC);

CREATE INDEX idx_friendships_second_user_created_id
    ON friendships(second_user_id, created_at DESC, id DESC);

--rollback DROP INDEX IF EXISTS idx_friendships_second_user_created_id;
--rollback DROP INDEX IF EXISTS idx_friendships_first_user_created_id;