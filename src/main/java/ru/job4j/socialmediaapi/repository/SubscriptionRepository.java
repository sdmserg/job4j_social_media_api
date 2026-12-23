package ru.job4j.socialmediaapi.repository;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface SubscriptionRepository
        extends JpaRepository<SubscriptionEntity, UUID> {

    Slice<SubscriptionEntity> findByFollowedIdOrderByCreatedAtDescIdDesc(
            UUID followedId, Pageable pageable
    );

    Slice<SubscriptionEntity> findByFollowerIdOrderByCreatedAtDescIdDesc(
            UUID followerId, Pageable pageable
    );
}