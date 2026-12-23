package ru.job4j.socialmediaapi.repository;

import com.github.dockerjava.zerodep.shaded.org.apache.hc.core5.http2.impl.io.FrameInputBuffer;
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
class FriendshipRepositoryTest extends PostgreSqlIntegrationTest {

    @Autowired
    private FriendshipRepository friendshipRepository;

    @Autowired
    private OfferFriendshipRepository offerFriendshipRepository;

    private record ExpectedFriendship(UUID id, UUID friendId, Instant createdAt) {
    }

    @Test
    @DisplayName("Друг находится с любой стороны канонической пары")
    void whenFriendshipExistsThenFoundFriendForBothUsers() {
        var firstUserId = UUID.fromString("00000000-0000-0000-0000-000000000001");
        var secondUserId = UUID.fromString("ffffffff-ffff-ffff-ffff-fffffffffff1");
        var firstOfferFriendshipId = UUID.randomUUID();
        var firstOfferCreatedAt = Instant.parse("2026-12-21T00:00:00Z");
        var thirdUserId = UUID.fromString("00000000-0000-0000-0000-000000000002");
        var fourthUserId = UUID.fromString("ffffffff-ffff-ffff-ffff-fffffffffff2");
        var secondOfferFriendshipId = UUID.randomUUID();
        var secondOfferCreatedAt = Instant.parse("2026-12-23T00:00:00Z");

        assertThat(offerFriendshipRepository.create(firstOfferFriendshipId, firstUserId, secondUserId, firstOfferCreatedAt.plusSeconds(20)))
                .isEqualTo(1);
        assertThat(offerFriendshipRepository.create(secondOfferFriendshipId, thirdUserId, fourthUserId, secondOfferCreatedAt))
                .isEqualTo(1);

        var firstSaved = friendshipRepository.save(
                new FriendshipEntity(
                        null,
                        firstUserId,
                        secondUserId,
                        firstOfferFriendshipId,
                        firstOfferCreatedAt.plusSeconds(10)
                )
        );
        var secondSaved = friendshipRepository.save(
                new FriendshipEntity(
                        null,
                        thirdUserId,
                        fourthUserId,
                        secondOfferFriendshipId,
                        secondOfferCreatedAt.plusSeconds(30)
                )
        );

        var pageable = PageRequest.of(0, 10);

        assertThat(friendshipRepository.findFriendships(firstUserId, pageable).getContent())
                .hasSize(1)
                .first()
                .usingRecursiveComparison()
                .isEqualTo(new ExpectedFriendship(firstSaved.getId(), secondUserId, firstOfferCreatedAt.plusSeconds(20)));

        assertThat(friendshipRepository.findFriendships(secondUserId, pageable).getContent())
                .hasSize(1)
                .first()
                .usingRecursiveComparison()
                .isEqualTo(new ExpectedFriendship(firstSaved.getId(), firstUserId, firstOfferCreatedAt.plusSeconds(20)));
    }
}