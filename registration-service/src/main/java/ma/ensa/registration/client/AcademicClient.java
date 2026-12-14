package ma.ensa.registration.client;

import io.github.resilience4j.core.IntervalFunction;
import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.retry.RetryConfig;

import ma.ensa.registration.dto.AcademicStudent;
import ma.ensa.registration.dto.AcademicCourse;
import ma.ensa.registration.dto.EligibilityResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import java.time.Duration;
import java.util.function.Supplier;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.HttpServerErrorException;

@Component
public class AcademicClient {

    private static final Logger log =
            LoggerFactory.getLogger(AcademicClient.class);

    private final RestClient academic;
    private final Retry retry;
    private final CircuitBreaker circuitBreaker;

    public AcademicClient(RestClient academic) {

        this.academic = academic;

        RetryConfig config = RetryConfig.custom()
                .maxAttempts(3)
                .intervalFunction(
                        IntervalFunction.ofExponentialRandomBackoff(
                                500L, 2.0, 0.25
                        )
                )
                .retryOnException(ex ->
                        ex instanceof ResourceAccessException
                                || ex instanceof HttpServerErrorException
                                .ServiceUnavailable
                                || ex instanceof HttpServerErrorException
                                .BadGateway
                                || ex instanceof HttpServerErrorException
                                .GatewayTimeout
                )
                .build();

        this.retry = Retry.of("academic-service", config);

        retry.getEventPublisher().onRetry(event ->
                log.warn(
                        "Academic retry numero {}",
                        event.getNumberOfRetryAttempts()
                )
        );
        CircuitBreakerConfig cbConfig =
                CircuitBreakerConfig.custom()
                        .failureRateThreshold(50)
                        .slidingWindowSize(5)
                        .minimumNumberOfCalls(5)
                        .waitDurationInOpenState(Duration.ofSeconds(10))
                        .permittedNumberOfCallsInHalfOpenState(2)
                        .recordException(ex ->
                                ex instanceof ResourceAccessException
                                        || ex instanceof HttpServerErrorException
                        )
                        .ignoreExceptions(
                                org.springframework.web.client.HttpClientErrorException.class
                        )
                        .build();

        this.circuitBreaker = CircuitBreaker.of(
                "academic-service", cbConfig
        );

        circuitBreaker.getEventPublisher()
                .onStateTransition(event ->
                        log.warn(
                                "Circuit Breaker : {}",
                                event.getStateTransition()
                        )
                );
    }

    public AcademicStudent getStudent(Long id) {

        return execute(() ->
                academic.get()
                        .uri("/api/academic/students/{id}", id)
                        .retrieve()
                        .body(AcademicStudent.class)
        );
    }

    public AcademicCourse getCourse(Long id) {

        return execute(() ->
                academic.get()
                        .uri("/api/academic/courses/{id}", id)
                        .retrieve()
                        .body(AcademicCourse.class)
        );
    }
    private <T> T execute(Supplier<T> supplier) {
        return circuitBreaker.executeSupplier(
                () -> retry.executeSupplier(supplier)
        );
    }

    public EligibilityResponse getEligibility(
            Long studentId, Long courseId) {

        return execute(() ->
                academic.get()
                        .uri(
                                "/api/academic/students/{s}/eligibility/{c}",
                                studentId, courseId
                        )
                        .retrieve()
                        .body(EligibilityResponse.class)
        );
    }
}