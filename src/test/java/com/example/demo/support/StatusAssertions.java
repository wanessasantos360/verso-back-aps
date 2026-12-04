package com.example.demo.support;

import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public final class StatusAssertions {

    private StatusAssertions() {
    }

    public static void assertStatus(ThrowingCallable chamada, HttpStatus esperado, String mensagem) {
        assertThatThrownBy(chamada)
                .isInstanceOfSatisfying(ResponseStatusException.class, e -> {
                    assertThat(e.getStatusCode()).isEqualTo(esperado);
                    assertThat(e.getReason()).isEqualTo(mensagem);
                });
    }
}
