package ru.job4j.socialmediaapi.repository;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface OfferFriendshipRepository
        extends JpaRepository<OfferFriendshipEntity, UUID> {

    Optional<OfferFriendshipEntity> findByFromUserIdAndToUserId(
            UUID fromUserId, UUID toUserId
    );

    @Modifying
    @Query(value = """
           INSERT INTO offer_friendships (
               id, from_user_id, to_user_id, status, created_at, updated_at
           )
           VALUES (:id, :fromUserId, :toUserId, 'PENDING', :now, :now)
           ON CONFLICT (from_user_id, to_user_id) DO NOTHING
           """, nativeQuery = true)
    int create(@Param("id") UUID id,
               @Param("fromUserId") UUID fromUserId,
               @Param("toUserId") UUID toUserId,
               @Param("now") Instant now);

    @Query("""
            SELECT offer
            FROM OfferFriendshipEntity offer
            WHERE offer.toUserId = :userId
            AND offer.status = ru.job4j.socialmediaapi.domain.OfferFriendshipStatus.PENDING
            ORDER BY offer.createdAt DESC, offer.id DESC
            """)
    Slice<OfferFriendshipEntity> findIncomingPendingOfferFriendships(@Param("userId") UUID userId, Pageable pageable);

    @Query("""
            SELECT offer
            FROM OfferFriendshipEntity offer
            WHERE offer.toUserId = :userId
            ORDER BY offer.createdAt DESC, offer.id DESC
            """)
    Slice<OfferFriendshipEntity> findIncomingOfferFriendshipsHistory(@Param("userId") UUID userId, Pageable pageable);

    @Query("""
            SELECT offer
            FROM OfferFriendshipEntity offer
            WHERE offer.fromUserId = :userId
            ORDER BY offer.createdAt DESC, offer.id DESC
            """)
    Slice<OfferFriendshipEntity> findOutgoingOfferFriendshipsHistory(@Param("userId") UUID userId, Pageable pageable);

    @Query("""
            SELECT offer
            FROM OfferFriendshipEntity offer
            WHERE offer.status = ru.job4j.socialmediaapi.domain.OfferFriendshipStatus.PENDING
            AND offer.fromUserId = :firstId
            AND offer.toUserId = :secondId
            ORDER BY offer.createdAt DESC, offer.id DESC
            """)
    Optional<OfferFriendshipEntity> findActiveOfferFriendships(@Param("firstId") UUID firstId, @Param("secondId") UUID secondId);
}