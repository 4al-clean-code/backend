package fr.esgi.clean.code.backend.infrastructure.adapter.in.rest;

import fr.esgi.clean.code.backend.application.port.in.CreateCardUseCase;
import fr.esgi.clean.code.backend.application.port.in.ListCardsUseCase;
import fr.esgi.clean.code.backend.domain.card.Tag;
import fr.esgi.clean.code.backend.infrastructure.adapter.in.rest.dto.CardResponse;
import fr.esgi.clean.code.backend.infrastructure.adapter.in.rest.dto.CreateCardRequest;
import fr.esgi.clean.code.backend.infrastructure.adapter.in.rest.dto.ErrorResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Objects;

@RestController
@RequestMapping("/cards")
@io.swagger.v3.oas.annotations.tags.Tag(name = "Cards")
public class CardController {

    private final CreateCardUseCase createCardUseCase;
    private final ListCardsUseCase listCardsUseCase;

    public CardController(CreateCardUseCase createCardUseCase, ListCardsUseCase listCardsUseCase) {
        this.createCardUseCase = Objects.requireNonNull(createCardUseCase, "Create card use case must not be null");
        this.listCardsUseCase = Objects.requireNonNull(listCardsUseCase, "List cards use case must not be null");
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(operationId = "createCard", summary = "Create a review card")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Card created", content = @Content(schema = @Schema(implementation = CardResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid card request", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Unexpected error", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public CardResponse createCard(@Valid @RequestBody CreateCardRequest request) {
        return CardResponse.from(createCardUseCase.createCard(request.toCommand()));
    }

    @GetMapping
    @Operation(operationId = "getCards", summary = "List review cards")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Cards", content = @Content(array = @ArraySchema(schema = @Schema(implementation = CardResponse.class)))),
            @ApiResponse(responseCode = "400", description = "Invalid tag filter", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Unexpected error", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public List<CardResponse> getCards(@RequestParam(required = false) List<String> tags) {
        List<Tag> requestedTags = tags == null ? List.of() : tags.stream().map(Tag::new).toList();
        return listCardsUseCase.listCards(requestedTags).stream().map(CardResponse::from).toList();
    }
}
