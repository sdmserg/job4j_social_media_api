package ru.job4j.socialmediaapi.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.job4j.socialmediaapi.domain.OfferFriendshipStatus;
import ru.job4j.socialmediaapi.repository.OfferFriendshipRepository;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import java.util.UUID;

@Service
public class OfferFriendshipService {
    private final OfferFriendshipRepository repository;

    public OfferFriendshipService(OfferFriendshipRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public Optional<CreateOfferFriendshipResponse> createOfferFriendship(CreateOfferFriendshipRequest request) {
        var fromUserid = request.fromUserId();
        var toUserId = request.toUserId();
        if (fromUserid.equals(toUserId)) {
            throw new SelfFriendshipRequestException();
        }
        UUID id = UUID.randomUUID();
        Instant now = Instant.now().truncatedTo(ChronoUnit.MICROS);
        if (repository.create(id, fromUserid, toUserId, now) == 0) {
            var existing = repository.findByFromUserIdAndToUserId(fromUserid, toUserId)
                    .orElseThrow();
            if (existing.getStatus() == OfferFriendshipStatus.REJECTED) {
                throw new OfferFriendshipAlreadyRejectedException();
            }
            return Optional.empty();
        }
        var saved = repository.findById(id).orElseThrow();
        return Optional.of(new CreateOfferFriendshipResponse(
                saved.getId(),
                saved.getFromUserId(),
                saved.getToUserId(),
                saved.getStatus(),
                saved.getCreatedAt()
        ));
    }

    public record CreateOfferFriendshipRequest(UUID fromUserId, UUID toUserId) {
    }

    public record CreateOfferFriendshipResponse(UUID id,
                                                UUID fromUserId,
                                                UUID toUserId,
                                                OfferFriendshipStatus status,
                                                Instant createdAt) {
    }

    public static class SelfFriendshipRequestException extends  RuntimeException {
    }

    public static class OfferFriendshipAlreadyRejectedException extends RuntimeException {
    }
}