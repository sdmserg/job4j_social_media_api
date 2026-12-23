package ru.job4j.socialmediaapi.repository;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.repository.NoRepositoryBean;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

@Getter
@Table(name = "friendships")
@Entity
@AllArgsConstructor(access = AccessLevel.PACKAGE)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class FriendshipEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "first_user_id", nullable = false)
    private UUID firstUserId;

    @Column(name = "second_user_id", nullable = false)
    private UUID secondUserId;

    @Column(name = "offer_friendship_id", nullable = false)
    private UUID offerFriendshipId;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Override
    public final boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof FriendshipEntity friendship)) {
            return false;
        }
        return Objects.equals(id, friendship.getId());
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}