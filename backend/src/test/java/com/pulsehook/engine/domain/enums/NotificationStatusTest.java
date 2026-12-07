package com.pulsehook.engine.domain.enums;

import com.pulsehook.engine.domain.exception.IllegalStateTransitionException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

class NotificationStatusTest {

    @ParameterizedTest(name = "Deve permitir transição válida de {0} para {1}")
    @CsvSource({
            "RECEBIDA, EM_PROCESSAMENTO",
            "EM_PROCESSAMENTO, ENTREGUE",
            "EM_PROCESSAMENTO, EM_RETENTATIVA",
            "EM_PROCESSAMENTO, FALHA_PERMANENTE",
            "EM_RETENTATIVA, EM_PROCESSAMENTO"
    })
    void shouldAllowValidStateTransitions(NotificationStatus current, NotificationStatus target) {
        assertTrue(current.canTransitionTo(target));
        assertEquals(target, current.transitionTo(target));
    }

    @ParameterizedTest(name = "Deve bloquear transição proibida de {0} para {1}")
    @CsvSource({
            "RECEBIDA, ENTREGUE",
            "RECEBIDA, EM_RETENTATIVA",
            "RECEBIDA, FALHA_PERMANENTE",
            "EM_PROCESSAMENTO, RECEBIDA",
            "EM_RETENTATIVA, ENTREGUE",
            "EM_RETENTATIVA, FALHA_PERMANENTE",
            "ENTREGUE, EM_PROCESSAMENTO",
            "ENTREGUE, FALHA_PERMANENTE",
            "ENTREGUE, EM_RETENTATIVA",
            "FALHA_PERMANENTE, ENTREGUE",
            "FALHA_PERMANENTE, EM_PROCESSAMENTO"
    })
    void shouldRejectForbiddenStateTransitions(NotificationStatus current, NotificationStatus target) {
        assertFalse(current.canTransitionTo(target));
        assertThrows(IllegalStateTransitionException.class, () -> current.transitionTo(target));
    }

    @Test
    @DisplayName("Deve permitir reprocessamento (replay) apenas quando estiver em FALHA_PERMANENTE")
    void shouldAllowReplayOnlyFromPermanentFailure() {
        assertEquals(NotificationStatus.EM_PROCESSAMENTO, NotificationStatus.FALHA_PERMANENTE.replay());

        assertThrows(IllegalStateTransitionException.class, () -> NotificationStatus.ENTREGUE.replay());
        assertThrows(IllegalStateTransitionException.class, () -> NotificationStatus.RECEBIDA.replay());
        assertThrows(IllegalStateTransitionException.class, () -> NotificationStatus.EM_PROCESSAMENTO.replay());
    }
}