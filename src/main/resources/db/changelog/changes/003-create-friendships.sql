--liquibase formatted sql

--changeset sdmserg:003
CREATE TABLE friendships (
    id UUID PRIMARY KEY,
    first_user_id UUID NOT NULL,
    second_user_id UUID NOT NULL,
    offer_friendship_id UUID NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT fk_friendships_offer_friendships
        FOREIGN KEY (offer_friendship_id) REFERENCES offer_friendships(id),
    CONSTRAINT chk_friendships_users_canonical_order
        CHECK (first_user_id < second_user_id),
    CONSTRAINT uq_friendships_users
        UNIQUE (first_user_id, second_user_id)
);

--rollback DROP TABLE friendships;