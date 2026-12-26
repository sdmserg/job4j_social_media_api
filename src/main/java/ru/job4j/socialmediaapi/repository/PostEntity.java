package ru.job4j.socialmediaapi.repository;

import jakarta.persistence.*;
import lombok.*;
import ru.job4j.socialmediaapi.domain.PostStatus;

import java.time.Instant;
import java.util.UUID;

@Table(name = "posts")
@Entity
@Getter
@AllArgsConstructor(access = AccessLevel.PACKAGE)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PostEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "author_id", nullable = false)
    private UUID authorId;

    @Column(nullable = false, length = 100)
    private String title;

    @Column(nullable = false)
    private String content;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private PostStatus status;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Override
    public final boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof PostEntity post)) {
            return false;
        }
        var currentId = getId();
        return currentId != null && currentId.equals(post.getId());
    }

    @Override
    public final int hashCode() {
        return PostEntity.class.hashCode();
    }
}