package ru.job4j.socialmediaapi.repository;

import java.time.Instant;
import java.util.UUID;

public interface FriendshipProjection {

    UUID getId();

    UUID getFriendId();

    Instant getCreatedAt();
}