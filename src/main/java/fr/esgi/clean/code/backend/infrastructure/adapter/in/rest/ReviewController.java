package fr.esgi.clean.code.backend.infrastructure.adapter.in.rest;

import fr.esgi.clean.code.backend.application.port.in.EvaluateMeasureUseCase;
import fr.esgi.clean.code.backend.application.port.in.ListCardsUseCase;
import fr.esgi.clean.code.backend.application.port.in.ReviewCardUseCase;
import fr.esgi.clean.code.backend.application.port.in.StartReviewSessionUseCase;
import fr.esgi.clean.code.backend.domain.card.Card;
import fr.esgi.clean.code.backend.domain.card.CardId;
import fr.esgi.clean.code.backend.domain.review.ReviewSession;
import fr.esgi.clean.code.backend.infrastructure.adapter.in.rest.dto.ErrorResponse;
import fr.esgi.clean.code.backend.infrastructure.adapter.in.rest.dto.EvaluationResponse;
import fr.esgi.clean.code.backend.infrastructure.adapter.in.rest.dto.MeasureRequest;
import fr.esgi.clean.code.backend.infrastructure.adapter.in.rest.dto.ReviewOutcomeResponse;
import fr.esgi.clean.code.backend.infrastructure.adapter.in.rest.dto.ReviewRequest;
import fr.esgi.clean.code.backend.infrastructure.adapter.in.rest.dto.ReviewSessionRequest;
import fr.esgi.clean.code.backend.infrastructure.adapter.in.rest.dto.ReviewSessionResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@RestController
@RequestMapping
@Tag(name = "Review")
public class ReviewController {

    private final StartReviewSessionUseCase startReviewSessionUseCase;
    private final ListCardsUseCase listCardsUseCase;
    private final EvaluateMeasureUseCase evaluateMeasureUseCase;
    private final ReviewCardUseCase reviewCardUseCase;

    public ReviewController(
            StartReviewSessionUseCase startReviewSessionUseCase,
            ListCardsUseCase listCardsUseCase,
            EvaluateMeasureUseCase evaluateMeasureUseCase,
            ReviewCardUseCase reviewCardUseCase
    ) {
        this.startReviewSessionUseCase = Objects.requireNonNull(startReviewSessionUseCase, "Start session use case must not be null");
        this.listCardsUseCase = Objects.requireNonNull(listCardsUseCase, "List cards use case must not be null");
        this.evaluateMeasureUseCase = Objects.requireNonNull(evaluateMeasureUseCase, "Evaluate measure use case must not be null");
        this.reviewCardUseCase = Objects.requireNonNull(reviewCardUseCase, "Review card use case must not be null");
    }

    @PostMapping("/review-sessions")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(operationId = "startReviewSession", summary = "Start a review session")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Review session started", content = @Content(schema = @Schema(implementation = ReviewSessionResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid session date", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "A session already exists for the date", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Unexpected error", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ReviewSessionResponse startReviewSession(@Valid @RequestBody(required = false) ReviewSessionRequest request) {
        Optional<java.time.LocalDate> date = request == null ? Optional.empty() : request.toDate();
        ReviewSession session = startReviewSessionUseCase.startSession(date);
        Map<CardId, Card> cardsById = listCardsUseCase.listCards(List.of()).stream()
                .collect(Collectors.toMap(Card::id, Function.identity()));
        List<Card> proposedCards = session.getProposedCardIds().stream()
                .map(cardId -> Optional.ofNullable(cardsById.get(cardId))
                        .orElseThrow(() -> new IllegalStateException("Proposed card is missing from the card repository")))
                .toList();
        return ReviewSessionResponse.from(session, proposedCards);
    }

    @PostMapping("/cards/{cardId}/evaluation")
    @Operation(operationId = "evaluateMeasure", summary = "Evaluate a measurement without changing the card")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Measurement evaluation", content = @Content(schema = @Schema(implementation = EvaluationResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid measurement or card identifier", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Card not found", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Unexpected error", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public EvaluationResponse evaluateMeasure(@PathVariable UUID cardId, @Valid @RequestBody MeasureRequest request) {
        return EvaluationResponse.from(evaluateMeasureUseCase.evaluateMeasure(new CardId(cardId), request.toMeasure()));
    }

    @PatchMapping("/cards/{cardId}/review")
    @Operation(operationId = "reviewCard", summary = "Review a card in the active session")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Review outcome", content = @Content(schema = @Schema(implementation = ReviewOutcomeResponse.class))),
            @ApiResponse(responseCode = "400", description = "Review is not allowed", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Card not found", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Unexpected error", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ReviewOutcomeResponse reviewCard(@PathVariable UUID cardId, @Valid @RequestBody ReviewRequest request) {
        return ReviewOutcomeResponse.from(reviewCardUseCase.reviewCard(request.toCommand(new CardId(cardId))));
    }
}
