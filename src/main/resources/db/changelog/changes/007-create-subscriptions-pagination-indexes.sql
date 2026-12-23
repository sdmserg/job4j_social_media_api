--liquibase formatted sql

--changeset sdmserg:007
CREATE INDEX idx_subscriptions_followed_created_id
    ON subscriptions(followed_id, created_at DESC, id DESC);

CREATE INDEX idx_subscriptions_follower_created_id
    ON subscriptions(follower_id, created_at DESC, id DESC);

--rollback DROP INDEX IF EXISTS idx_subscriptions_follower_created_id;
--rollback DROP INDEX IF EXISTS idx_subscriptions_followed_created_id;