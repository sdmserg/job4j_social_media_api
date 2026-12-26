--liquibase formatted sql

--changeset sdmserg:011
CREATE INDEX idx_posts_author_created_id
    ON posts(author_id, created_at DESC, id DESC);

--rollback DROP INDEX idx_posts_author_created_id;