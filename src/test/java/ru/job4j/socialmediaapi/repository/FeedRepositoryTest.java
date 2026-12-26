package ru.job4j.socialmediaapi.repository;


import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.liquibase.autoconfigure.LiquibaseAutoConfiguration;
import ru.job4j.socialmediaapi.domain.PostStatus;
import ru.job4j.socialmediaapi.support.PostgreSqlIntegrationTest;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(
        replace = AutoConfigureTestDatabase.Replace.NONE
)
@ImportAutoConfiguration(LiquibaseAutoConfiguration.class)
public class FeedRepositoryTest extends PostgreSqlIntegrationTest {

    @Autowired
    private SubscriptionRepository subscriptionRepository;

    @Autowired
    private PostRepository postRepository;

    @Autowired
    private FeedRepository feedRepository;

    @Test
    @DisplayName("Должен возвращать посты авторов, на которых подписан пользователь, в порядке убывания даты создания и id")
    void whenFindFeedThenReturnSubscribedPublishedPostsOrderedByCreatedAtAndIdDesc() {
        var followerId = UUID.randomUUID();
        var followedId = UUID.randomUUID();
        var anotherAuthorId = UUID.randomUUID();
        var createdAt = Instant.parse("2026-12-26T21:30:00Z");
        var updated = createdAt;
        subscriptionRepository.save(
                new SubscriptionEntity(
                        null,
                        followerId,
                        followedId,
                        createdAt
                )
        );
        var firstFollowedPost = new PostEntity(
                null,
                followedId,
                "First Post",
                "Content first post",
                PostStatus.PUBLISHED,
                createdAt,
                updated
        );
        var secondFollowedPost = new PostEntity(
                null,
                followedId,
                "Second Post",
                "Content second post",
                PostStatus.PUBLISHED,
                createdAt,
                updated
        );
        var thirdFollowedPost = new PostEntity(
                null,
                followedId,
                "Third Post",
                "Content third post",
                PostStatus.PUBLISHED,
                createdAt,
                updated
        );
        var anotherAuthorPost = new PostEntity(
              null,
              anotherAuthorId,
              "Another author post",
              "Content another author",
                PostStatus.PUBLISHED,
                createdAt,
                updated
        );
        postRepository.saveAll(List.of(
                firstFollowedPost,
                secondFollowedPost,
                thirdFollowedPost,
                anotherAuthorPost
        ));
        var feedPosts = feedRepository.findFeed(followerId, 10, 0);
        var actualPostIds = feedPosts.stream()
                .map(PostEntity::getId)
                .toList();
        var actualAuthorIds = feedPosts.stream()
                .map(PostEntity::getAuthorId)
                .toList();
        var expectedPostIds = List.of(
                firstFollowedPost.getId(),
                secondFollowedPost.getId(),
                thirdFollowedPost.getId()
        ).stream()
                .sorted(Comparator.reverseOrder())
                .toList();
        assertThat(actualPostIds).hasSize(3);
        assertThat(actualPostIds).containsExactlyInAnyOrderElementsOf(expectedPostIds);
        assertThat(actualAuthorIds).containsOnly(followedId);
    }
}