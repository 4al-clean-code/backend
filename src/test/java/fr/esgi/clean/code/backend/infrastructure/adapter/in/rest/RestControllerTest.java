package fr.esgi.clean.code.backend.infrastructure.adapter.in.rest;

import fr.esgi.clean.code.backend.application.port.in.CreateCardUseCase;
import fr.esgi.clean.code.backend.application.port.in.EvaluateMeasureUseCase;
import fr.esgi.clean.code.backend.application.port.in.ListCardsUseCase;
import fr.esgi.clean.code.backend.application.port.in.ListMetricsUseCase;
import fr.esgi.clean.code.backend.application.port.in.ReviewCardUseCase;
import fr.esgi.clean.code.backend.application.port.in.StartReviewSessionUseCase;
import fr.esgi.clean.code.backend.domain.card.Card;
import fr.esgi.clean.code.backend.domain.card.CardId;
import fr.esgi.clean.code.backend.domain.card.Level;
import fr.esgi.clean.code.backend.domain.card.ModulePath;
import fr.esgi.clean.code.backend.domain.card.OwnerId;
import fr.esgi.clean.code.backend.domain.card.Tag;
import fr.esgi.clean.code.backend.domain.card.Threshold;
import fr.esgi.clean.code.backend.domain.exception.CardAlreadyReviewedException;
import fr.esgi.clean.code.backend.domain.exception.CardAlreadyStabilizedException;
import fr.esgi.clean.code.backend.domain.exception.CardNotFoundException;
import fr.esgi.clean.code.backend.domain.exception.CardNotInSessionException;
import fr.esgi.clean.code.backend.domain.exception.InvalidMeasureException;
import fr.esgi.clean.code.backend.domain.exception.InvalidModulePathException;
import fr.esgi.clean.code.backend.domain.exception.InvalidTagException;
import fr.esgi.clean.code.backend.domain.exception.InvalidThresholdException;
import fr.esgi.clean.code.backend.domain.exception.NoActiveReviewSessionException;
import fr.esgi.clean.code.backend.domain.exception.SessionAlreadyExistsException;
import fr.esgi.clean.code.backend.domain.exception.UnknownMetricException;
import fr.esgi.clean.code.backend.domain.metric.Metric;
import fr.esgi.clean.code.backend.domain.metric.MetricCatalog;
import fr.esgi.clean.code.backend.domain.review.Evaluation;
import fr.esgi.clean.code.backend.domain.review.Measure;
import fr.esgi.clean.code.backend.domain.review.ReviewOutcome;
import fr.esgi.clean.code.backend.domain.review.ReviewSession;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {MetricController.class, CardController.class, ReviewController.class})
class RestControllerTest {

    private static final String CARD_ID = "00000000-0000-4000-8000-000000000001";

    @Autowired
    MockMvc mvc;

    @MockitoBean
    ListMetricsUseCase listMetricsUseCase;

    @MockitoBean
    ListCardsUseCase listCardsUseCase;

    @MockitoBean
    CreateCardUseCase createCardUseCase;

    @MockitoBean
    StartReviewSessionUseCase startReviewSessionUseCase;

    @MockitoBean
    EvaluateMeasureUseCase evaluateMeasureUseCase;

    @MockitoBean
    ReviewCardUseCase reviewCardUseCase;

    private final Metric metric = new MetricCatalog().findByCode("TEST_COVERAGE");
    private final Card card = new Card(
            CardId.from(CARD_ID), OwnerId.ANONYMOUS, new ModulePath("src/main"), metric,
            new Threshold(new BigDecimal("80")), List.of(new Tag("backend")), Level.LEVEL_1, null
    );

    @BeforeEach
    void setUp() {
        when(listMetricsUseCase.listMetrics()).thenReturn(List.of(metric));
        when(listCardsUseCase.listCards(any())).thenReturn(List.of(card));
        when(createCardUseCase.createCard(any())).thenReturn(card);
        when(startReviewSessionUseCase.startSession(any())).thenReturn(new ReviewSession(
                OwnerId.ANONYMOUS, LocalDate.of(2026, 12, 8), List.of(card.id())
        ));
        when(evaluateMeasureUseCase.evaluateMeasure(any(), any())).thenReturn(card.evaluate(Measure.of("85")));
        when(reviewCardUseCase.reviewCard(any())).thenReturn(new ReviewOutcome(
                card, card.evaluate(Measure.of("85")), Level.LEVEL_1, false
        ));
    }

    @Test
    void servesMetricsAndCardsWithRepeatedTagFilters() throws Exception {
        mvc.perform(get("/metrics"))
                .andExpect(status().isOk())
                .andExpect(content().json("[{\"code\":\"TEST_COVERAGE\",\"label\":\"Couverture de test\",\"unit\":\"%\",\"comparison\":\"AT_LEAST\"}]"));

        mvc.perform(get("/cards").param("tags", "backend", "quality"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(CARD_ID))
                .andExpect(jsonPath("$[0].metric").value("TEST_COVERAGE"))
                .andExpect(jsonPath("$[0].lastReviewDate").value((Object) null));
    }

    @Test
    void createsCardsAndStartsSessionsWithSwaggerFieldNames() throws Exception {
        mvc.perform(post("/cards")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"module\":\"src/main\",\"metric\":\"TEST_COVERAGE\",\"threshold\":80,\"tags\":[\"backend\"]}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(CARD_ID))
                .andExpect(jsonPath("$.threshold").value(80))
                .andExpect(jsonPath("$.lastReviewDate").value((Object) null));

        mvc.perform(post("/review-sessions"))
                .andExpect(status().isCreated())
                .andExpect(content().json("{\"date\":\"2026-12-08\",\"cards\":[{\"id\":\"" + CARD_ID
                        + "\",\"module\":\"src/main\",\"metric\":\"TEST_COVERAGE\",\"threshold\":80,\"tags\":[\"backend\"],\"level\":\"LEVEL_1\",\"lastReviewDate\":null}]}"));
    }

    @Test
    void createsCardWithoutTagsBecauseTagsAreOptionalInTheContract() throws Exception {
        mvc.perform(post("/cards")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"module\":\"src/main\",\"metric\":\"TEST_COVERAGE\",\"threshold\":80}"))
                .andExpect(status().isCreated());
    }

    @Test
    void keepsFrameworkStatusesForUnknownRoutesMethodsAndMediaTypes() throws Exception {
        mvc.perform(get("/unknown"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Not Found"));

        mvc.perform(delete("/cards"))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(jsonPath("$.message").value("Method Not Allowed"));

        mvc.perform(post("/cards").contentType(MediaType.TEXT_PLAIN).content("card"))
                .andExpect(status().isUnsupportedMediaType())
                .andExpect(jsonPath("$.message").value("Unsupported Media Type"));
    }

    @Test
    void allowsCrossOriginCallsFromAnyFrontendOrigin() throws Exception {
        mvc.perform(options("/cards")
                        .header("Origin", "http://localhost:3000")
                        .header("Access-Control-Request-Method", "POST")
                        .header("Access-Control-Request-Headers", "content-type"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:3000"));
    }

    @Test
    void evaluatesAndReviewsCardsUsingTheSixContractRoutes() throws Exception {
        mvc.perform(post("/cards/{cardId}/evaluation", CARD_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"measuredValue\":85}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.measuredValue").value(85))
                .andExpect(jsonPath("$.threshold").value(80))
                .andExpect(jsonPath("$.conformity").value("CONFORM"));

        mvc.perform(patch("/cards/{cardId}/review", CARD_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"measuredValue\":85}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.card.id").value(CARD_ID))
                .andExpect(jsonPath("$.previousLevel").value("LEVEL_1"))
                .andExpect(jsonPath("$.waived").value(false));
    }

    @Test
    void mapsDomainFailuresToBadRequestNotFoundAndConflict() throws Exception {
        when(createCardUseCase.createCard(any())).thenThrow(new UnknownMetricException("UNKNOWN"));
        mvc.perform(post("/cards").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"module\":\"src/main\",\"metric\":\"UNKNOWN\",\"threshold\":80,\"tags\":[]}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Unknown metric code: UNKNOWN"));

        when(evaluateMeasureUseCase.evaluateMeasure(any(), any())).thenThrow(new CardNotFoundException(card.id()));
        mvc.perform(post("/cards/{cardId}/evaluation", CARD_ID).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"measuredValue\":1}"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Card not found: " + CARD_ID));

        when(startReviewSessionUseCase.startSession(any())).thenThrow(new SessionAlreadyExistsException(LocalDate.of(2026, 12, 8)));
        mvc.perform(post("/review-sessions"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("A review session already exists for date: 2026-12-08"));
    }

    @Test
    void mapsReviewStateAndValueFailuresToBadRequest() throws Exception {
        for (RuntimeException exception : List.of(
                new InvalidThresholdException(new BigDecimal("0")),
                new InvalidMeasureException(new BigDecimal("-1")),
                new InvalidModulePathException(),
                new InvalidTagException(),
                new CardNotInSessionException(card.id()),
                new CardAlreadyReviewedException(card.id()),
                new CardAlreadyStabilizedException(),
                new NoActiveReviewSessionException()
        )) {
            doThrow(exception).when(reviewCardUseCase).reviewCard(any());
            mvc.perform(patch("/cards/{cardId}/review", CARD_ID)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"measuredValue\":85}"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message").value(exception.getMessage()));
        }
    }

    @Test
    void mapsMalformedRequestsAndUnexpectedFailures() throws Exception {
        mvc.perform(post("/cards").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"module\":\" \",\"metric\":\"TEST_COVERAGE\",\"threshold\":0,\"tags\":[]}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").isNotEmpty());

        mvc.perform(post("/cards").contentType(MediaType.APPLICATION_JSON).content("{invalid"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").isNotEmpty());

        mvc.perform(post("/cards/{cardId}/evaluation", "not-a-uuid").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"measuredValue\":1}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").isNotEmpty());

        when(listMetricsUseCase.listMetrics()).thenThrow(new IllegalStateException("private failure"));
        mvc.perform(get("/metrics"))
                .andExpect(status().isInternalServerError())
                .andExpect(content().json("{\"message\":\"Internal server error\"}"));
    }
}
