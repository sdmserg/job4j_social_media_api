package ru.job4j.socialmediaapi.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.job4j.socialmediaapi.service.OfferFriendshipService;

import java.util.UUID;

@RestController
@RequestMapping("/api/offer-friendships")
public class OfferFriendshipController {

    private final OfferFriendshipService service;

    public OfferFriendshipController(OfferFriendshipService service) {
        this.service = service;
    }

    @PostMapping("/create")
    public ResponseEntity<OfferFriendshipService.CreateOfferFriendshipResponse> create(
            @Valid @RequestBody CreateRequest request) {
        var serviceRequest = new OfferFriendshipService.CreateOfferFriendshipRequest(
                request.fromUserId(), request.toUserId()
        );
        return service.createOfferFriendship(serviceRequest)
                .map(offer -> ResponseEntity.status(HttpStatus.CREATED).body(offer))
                .orElseGet(() -> ResponseEntity.noContent().build());
    }

    @ExceptionHandler(OfferFriendshipService.SelfFriendshipRequestException.class)
    ResponseEntity<ErrorResponse> handleSelfRequest(HttpServletRequest request) {
        var status = HttpStatus.UNPROCESSABLE_CONTENT;
        var errorResponse = new ErrorResponse(
               status.value(),
               status.getReasonPhrase(),
                "SELF_OFFER_FRIENDSHIP_NOT_ALLOWED",
                "Нельзя отправить предложение дружбы самому себе",
                request.getRequestURI()
        );
        return ResponseEntity.
                status(status)
                .body(errorResponse);
    }

    @ExceptionHandler(OfferFriendshipService.OfferFriendshipAlreadyRejectedException.class)
    ResponseEntity<ErrorResponse> handleRejectedRequest(HttpServletRequest request) {
        var status = HttpStatus.CONFLICT;
        var errorResponse = new ErrorResponse(
              status.value(),
              status.getReasonPhrase(),
              "OFFER_FRIENDSHIP_ALREADY_REJECTED",
                "Предложение о дружбе ранее было отклонено",
                request.getRequestURI()
        );
        return ResponseEntity.status(status).body(errorResponse);
    }

    public record CreateRequest(@NotNull UUID fromUserId, @NotNull UUID toUserId) {
    }

    public record ErrorResponse(
          int status,
          String error,
          String code,
          String message,
          String path
    ) {
    }
}