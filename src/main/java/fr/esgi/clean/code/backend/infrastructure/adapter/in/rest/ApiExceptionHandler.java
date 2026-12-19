package fr.esgi.clean.code.backend.infrastructure.adapter.in.rest;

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
import fr.esgi.clean.code.backend.infrastructure.adapter.in.rest.dto.ErrorResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
public class ApiExceptionHandler {

    private static final Logger LOGGER = LoggerFactory.getLogger(ApiExceptionHandler.class);

    @ExceptionHandler({
            InvalidThresholdException.class,
            InvalidMeasureException.class,
            UnknownMetricException.class,
            InvalidTagException.class,
            InvalidModulePathException.class,
            CardNotInSessionException.class,
            CardAlreadyReviewedException.class,
            CardAlreadyStabilizedException.class,
            NoActiveReviewSessionException.class
    })
    ResponseEntity<ErrorResponse> badRequest(RuntimeException exception) {
        return response(HttpStatus.BAD_REQUEST, exception.getMessage());
    }

    @ExceptionHandler({
            MethodArgumentNotValidException.class,
            HttpMessageNotReadableException.class,
            MethodArgumentTypeMismatchException.class,
            MissingServletRequestParameterException.class
    })
    ResponseEntity<ErrorResponse> malformedRequest(Exception exception) {
        String message = exception instanceof MethodArgumentNotValidException validationException
                ? validationMessage(validationException)
                : "Invalid request";
        return response(HttpStatus.BAD_REQUEST, message);
    }

    @ExceptionHandler(CardNotFoundException.class)
    ResponseEntity<ErrorResponse> notFound(CardNotFoundException exception) {
        return response(HttpStatus.NOT_FOUND, exception.getMessage());
    }

    @ExceptionHandler(SessionAlreadyExistsException.class)
    ResponseEntity<ErrorResponse> conflict(SessionAlreadyExistsException exception) {
        return response(HttpStatus.CONFLICT, exception.getMessage());
    }

    @ExceptionHandler(Exception.class)
    ResponseEntity<ErrorResponse> internalError(Exception exception) {
        if (exception instanceof org.springframework.web.ErrorResponse frameworkError) {
            return frameworkErrorResponse(frameworkError);
        }
        LOGGER.error("Unhandled API exception", exception);
        return response(HttpStatus.INTERNAL_SERVER_ERROR, "Internal server error");
    }

    private ResponseEntity<ErrorResponse> frameworkErrorResponse(org.springframework.web.ErrorResponse frameworkError) {
        HttpStatusCode status = frameworkError.getStatusCode();
        HttpStatus knownStatus = HttpStatus.resolve(status.value());
        String reason = knownStatus == null ? "Request failed" : knownStatus.getReasonPhrase();
        return ResponseEntity.status(status)
                .headers(frameworkError.getHeaders())
                .body(new ErrorResponse(reason));
    }

    private String validationMessage(MethodArgumentNotValidException exception) {
        return exception.getBindingResult().getFieldErrors().stream()
                .findFirst()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .orElse("Invalid request");
    }

    private ResponseEntity<ErrorResponse> response(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(new ErrorResponse(message));
    }
}
