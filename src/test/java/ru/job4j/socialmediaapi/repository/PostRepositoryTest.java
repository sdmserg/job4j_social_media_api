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
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ImportAutoConfiguration(LiquibaseAutoConfiguration.class)
public class PostRepositoryTest extends PostgreSqlIntegrationTest {

    @Autowired
    private PostRepository postRepository;

    @Test
    @DisplayName("При изменении статуса публикации на DELETED поиск по статусу PUBLISHED не находит её")
    void whenSavePostAndChangeStatusToDeletedThenFindByIdAndPublishedStatusReturnsEmpty() {
        var authorId = UUID.randomUUID();
        var title = "Test post";
        var content = "This is a test post.";
        var now = Instant.parse("2026-12-26T18:10:00Z");
        var post = new PostEntity(
                null,
                authorId,
                title,
                content,
                PostStatus.PUBLISHED,
                now,
                now
        );
        var savedPost = postRepository.saveAndFlush(post);
        var expectedPost = postRepository.findByIdAndStatus(savedPost.getId(), PostStatus.PUBLISHED)
                        .orElseThrow();
        assertThat(savedPost).usingRecursiveComparison().isEqualTo(expectedPost);
        var updatedPost = new PostEntity(
                savedPost.getId(),
                authorId,
                title,
                content,
                PostStatus.DELETED,
                now,
                now.plusSeconds(100)
        );
        postRepository.saveAndFlush(updatedPost);
        var expectedUpdatedPost = postRepository
                .findByIdAndStatus(savedPost.getId(), PostStatus.PUBLISHED);
        assertThat(expectedUpdatedPost).isEmpty();
        var deletedPost = postRepository.findByIdAndStatus(savedPost.getId(), PostStatus.DELETED)
                .orElseThrow();
        assertThat(deletedPost).usingRecursiveComparison().isEqualTo(updatedPost);
    }
}