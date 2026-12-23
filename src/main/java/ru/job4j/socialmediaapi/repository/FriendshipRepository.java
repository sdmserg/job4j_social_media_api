package ru.job4j.socialmediaapi.repository;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.UUID;

public interface FriendshipRepository
        extends JpaRepository<FriendshipEntity, UUID> {

    @Query("""
            SELECT f.id AS id,
            CASE WHEN f.firstUserId = :userId THEN f.secondUserId
            ELSE f.firstUserId END AS friendId,
            f.createdAt AS createdAt
            FROM FriendshipEntity f
            WHERE f.firstUserId = :userId
            OR f.secondUserId = :userId
            ORDER BY f.createdAt DESC, f.id DESC
            """
    )
    Slice<FriendshipProjection> findFriendships(@Param("userId") UUID userId, Pageable pageable);
}