package ru.checkdev.auth.service;

import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CircuitBreakerTest {

    @Test
    void whenActionIsSuccessfulThenReturnResult() {
        var circuitBreaker = new CircuitBreaker(2);

        var result = circuitBreaker.exec(() -> "success", "default");

        assertThat(result).isEqualTo("success");
    }

    @Test
    void whenFailuresReachThresholdThenOpenCircuitBreaker() {
        var circuitBreaker = new CircuitBreaker(2);

        var first = circuitBreaker.exec(() -> {
            throw new IllegalStateException("service failure");
        }, "default");
        var second = circuitBreaker.exec(() -> {
            throw new IllegalStateException("service failure");
        }, "default");

        assertThat(first).isEqualTo("default");
        assertThat(second).isEqualTo("default");
        assertThatThrownBy(() -> circuitBreaker.exec(() -> "success", "default"))
                .isInstanceOf(CircuitBreaker.CircuitBreakerOpenException.class)
                .hasMessage("Circuit Breaker is OPEN. Request skipped.");
    }

    @Test
    void whenCircuitBreakerIsOpenThenActionIsNotExecuted() {
        var circuitBreaker = new CircuitBreaker(1);
        var attempts = new AtomicInteger();
        circuitBreaker.exec(() -> {
            throw new IllegalStateException("service failure");
        }, "default");

        assertThatThrownBy(() -> circuitBreaker.exec(() -> {
            attempts.incrementAndGet();
            return "success";
        }, "default"))
                .isInstanceOf(CircuitBreaker.CircuitBreakerOpenException.class);
        assertThat(attempts.get()).isZero();
    }
}
