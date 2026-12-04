--liquibase formatted sql

--changeset sdmserg:006
CREATE INDEX idx_subscriptions_follower_id
    ON subscriptions(follower_id);

CREATE INDEX idx_subscriptions_followed_id
    ON subscriptions(followed_id);

--rollback DROP INDEX idx_subscriptions_followed_id;
--rollback DROP INDEX idx_subscriptions_follower_id;