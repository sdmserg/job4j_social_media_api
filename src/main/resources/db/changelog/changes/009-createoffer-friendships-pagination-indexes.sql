--liquibase formatted sql

--changeset sdmserg:009
CREATE INDEX idx_offer_friendships_from_user_created_id
    ON offer_friendships(from_user_id, created_at DESC, id DESC);

CREATE INDEX idx_offer_friendships_to_user_created_id
    ON offer_friendships(to_user_id, created_at DESC, id DESC);

--rollback DROP INDEX IF EXISTS idx_offer_friendships_to_user_created_id;
--rollback DROP INDEX IF EXISTS idx_offer_friendships_from_user_created_id;