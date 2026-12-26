package ru.job4j.socialmediaapi.repository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface FeedRepository extends Repository<PostEntity, UUID> {

    @Query(value = """
            SELECT p.*
            FROM posts p
            JOIN subscriptions s
            ON p.author_id = s.followed_id
            AND p.status = 'PUBLISHED'
            AND s.follower_id = :userId
            ORDER BY p.created_at DESC, p.id DESC
            LIMIT :limit OFFSET :offset
            """, nativeQuery = true)
    List<PostEntity> findFeed(@Param("userId") UUID userId,
                              @Param("limit") int limit,
                              @Param("offset") int offset);
}