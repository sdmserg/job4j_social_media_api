package ru.job4j.socialmediaapi.repository;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.liquibase.autoconfigure.LiquibaseAutoConfiguration;
import org.springframework.data.domain.PageRequest;
import ru.job4j.socialmediaapi.support.PostgreSqlIntegrationTest;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(
        replace = AutoConfigureTestDatabase.Replace.NONE
)
@ImportAutoConfiguration(LiquibaseAutoConfiguration.class)
public class SubscriptionRepositoryTest extends PostgreSqlIntegrationTest {

    @Autowired
    private SubscriptionRepository subscriptionRepository;

    @Test
    @DisplayName("Список подписчиков учитывает направление связи")
    void whenUserFollowsAnotherThenOnlyFollowedUserHasFollower() {
           var followerId = UUID.randomUUID();
           var followedId = UUID.randomUUID();
           var now = Instant.parse("2026-12-23T00:00:00Z");
           var saved = subscriptionRepository.save(
                   new SubscriptionEntity(
                           null,
                           followerId,
                           followedId,
                           now
                   )
           );
           var pageable = PageRequest.of(0, 10);
           var expectedFollowers = subscriptionRepository
                .findByFollowedIdOrderByCreatedAtDescIdDesc(followedId, pageable);
           var reverseFollowers = subscriptionRepository
                .findByFollowedIdOrderByCreatedAtDescIdDesc(followerId, pageable);
           assertThat(expectedFollowers.getContent())
                   .map(SubscriptionEntity::getFollowerId)
                   .containsExactly(followerId);
           assertThat(reverseFollowers.getContent()).isEmpty();
    }
}