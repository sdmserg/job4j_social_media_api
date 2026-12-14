package ru.job4j.socialmediaapi.controller;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import ru.job4j.socialmediaapi.domain.OfferFriendshipStatus;
import ru.job4j.socialmediaapi.repository.OfferFriendshipRepository;
import ru.job4j.socialmediaapi.support.PostgreSqlIntegrationTest;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class OfferFriendshipControllerIntegrationTest extends PostgreSqlIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private OfferFriendshipRepository repository;

    @Test
    @DisplayName("Создание возвращает 201, а повтор возвращает 204 и сохраняет исходную заявку")
    void whenCreateAndRepeatThenKeepOriginalPendingOffer() throws Exception {
        var fromUserId = UUID.randomUUID();
        var toUserId = UUID.randomUUID();

        var response = createOffer(fromUserId, toUserId).andExpect(status().isCreated());
        var created = repository.findByFromUserIdAndToUserId(fromUserId, toUserId).orElseThrow();
        assertThat(created.getStatus()).isEqualTo(OfferFriendshipStatus.PENDING);
        response.andExpect(jsonPath("$.id").value(created.getId().toString()))
                .andExpect(jsonPath("$.fromUserId").value(fromUserId.toString()))
                .andExpect(jsonPath("$.toUserId").value(toUserId.toString()))
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.createdAt").value(created.getCreatedAt().toString()));

        createOffer(fromUserId, toUserId)
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));
        var afterRepeat = repository.findByFromUserIdAndToUserId(fromUserId, toUserId).orElseThrow();
        assertThat(afterRepeat).usingRecursiveComparison().isEqualTo(created);
    }

    @Test
    @DisplayName("Заявка самому себе возвращает 422 и не сохраняется")
    void whenCreateOfferToSelfThenRejectWithoutSaving() throws Exception {
        UUID userId = UUID.randomUUID();

        createOffer(userId, userId)
                .andExpect(status().isUnprocessableContent())
                .andExpect(
                        jsonPath("$.code")
                                .value("SELF_OFFER_FRIENDSHIP_NOT_ALLOWED")
                );
        assertThat(repository.findByFromUserIdAndToUserId(userId, userId)).isEmpty();
    }

    private ResultActions createOffer(UUID fromUserId, UUID toUserId) throws Exception {
        return mockMvc.perform(post("/api/offer-friendships/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"fromUserId": "%s", "toUserId": "%s"}
                        """.formatted(fromUserId, toUserId)));
    }
}