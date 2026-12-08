package fr.esgi.clean.code.backend.infrastructure.config;

import fr.esgi.clean.code.backend.application.port.in.CreateCardUseCase;
import fr.esgi.clean.code.backend.application.port.in.EvaluateMeasureUseCase;
import fr.esgi.clean.code.backend.application.port.in.ListCardsUseCase;
import fr.esgi.clean.code.backend.application.port.in.ListMetricsUseCase;
import fr.esgi.clean.code.backend.application.port.in.ReviewCardUseCase;
import fr.esgi.clean.code.backend.application.port.in.StartReviewSessionUseCase;
import fr.esgi.clean.code.backend.application.port.out.CardRepository;
import fr.esgi.clean.code.backend.application.port.out.CurrentUserProvider;
import fr.esgi.clean.code.backend.application.port.out.ReviewReminderPort;
import fr.esgi.clean.code.backend.application.port.out.ReviewSessionRepository;
import fr.esgi.clean.code.backend.application.service.CreateCardService;
import fr.esgi.clean.code.backend.application.service.EvaluateMeasureService;
import fr.esgi.clean.code.backend.application.service.ListCardsService;
import fr.esgi.clean.code.backend.application.service.ListMetricsService;
import fr.esgi.clean.code.backend.application.service.ReviewCardService;
import fr.esgi.clean.code.backend.application.service.StartReviewSessionService;
import fr.esgi.clean.code.backend.domain.metric.MetricCatalog;
import fr.esgi.clean.code.backend.domain.review.CalendarDueDatePolicy;
import fr.esgi.clean.code.backend.domain.review.DueDatePolicy;
import fr.esgi.clean.code.backend.infrastructure.adapter.out.auth.FixedUserProvider;
import fr.esgi.clean.code.backend.infrastructure.adapter.out.notification.NoOpReviewReminder;
import fr.esgi.clean.code.backend.infrastructure.adapter.out.persistence.SqliteCardRepository;
import fr.esgi.clean.code.backend.infrastructure.adapter.out.persistence.SqliteReviewSessionRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Objects;

@Configuration
public class BeanConfig {

    @Bean
    MetricCatalog metricCatalog() {
        return new MetricCatalog();
    }

    @Bean
    Clock clock() {
        return Clock.systemDefaultZone();
    }

    @Bean
    CalendarDueDatePolicy calendarDueDatePolicy(@Value("${review.first-day}") LocalDate firstDay) {
        return new CalendarDueDatePolicy(firstDay);
    }

    @Bean
    FixedUserProvider fixedUserProvider() {
        return new FixedUserProvider();
    }

    @Bean
    NoOpReviewReminder noOpReviewReminder() {
        return new NoOpReviewReminder();
    }

    @Bean
    TransactionTemplate transactionTemplate(PlatformTransactionManager transactionManager) {
        return new TransactionTemplate(transactionManager);
    }

    @Bean
    CardRepository cardRepository(JdbcClient jdbcClient, MetricCatalog metricCatalog, TransactionTemplate transactionTemplate) {
        return new SqliteCardRepository(jdbcClient, metricCatalog, transactionTemplate);
    }

    @Bean
    ReviewSessionRepository reviewSessionRepository(JdbcClient jdbcClient, TransactionTemplate transactionTemplate) {
        return new SqliteReviewSessionRepository(jdbcClient, transactionTemplate);
    }

    @Bean
    ListMetricsUseCase listMetricsUseCase(MetricCatalog metricCatalog) {
        return new ListMetricsService(metricCatalog);
    }

    @Bean
    CreateCardUseCase createCardUseCase(
            CardRepository cardRepository,
            MetricCatalog metricCatalog,
            CurrentUserProvider currentUserProvider
    ) {
        return new CreateCardService(cardRepository, metricCatalog, currentUserProvider);
    }

    @Bean
    ListCardsUseCase listCardsUseCase(CardRepository cardRepository, CurrentUserProvider currentUserProvider) {
        return new ListCardsService(cardRepository, currentUserProvider);
    }

    @Bean
    StartReviewSessionUseCase startReviewSessionUseCase(
            CardRepository cardRepository,
            ReviewSessionRepository reviewSessionRepository,
            DueDatePolicy dueDatePolicy,
            CurrentUserProvider currentUserProvider,
            Clock clock
    ) {
        return new StartReviewSessionService(cardRepository, reviewSessionRepository, dueDatePolicy, currentUserProvider, clock);
    }

    @Bean
    EvaluateMeasureUseCase evaluateMeasureUseCase(CardRepository cardRepository, CurrentUserProvider currentUserProvider) {
        return new EvaluateMeasureService(cardRepository, currentUserProvider);
    }

    @Bean
    ReviewCardUseCase reviewCardUseCase(
            CardRepository cardRepository,
            ReviewSessionRepository reviewSessionRepository,
            CurrentUserProvider currentUserProvider,
            TransactionTemplate transactionTemplate
    ) {
        ReviewCardService service = new ReviewCardService(cardRepository, reviewSessionRepository, currentUserProvider);
        return command -> Objects.requireNonNull(
                transactionTemplate.execute(status -> service.reviewCard(command)),
                "Review transaction did not return an outcome"
        );
    }
}
