package com.pulsehook.engine.domain.enums;

import com.pulsehook.engine.domain.exception.IllegalStateTransitionException;

import java.util.Set;

public enum NotificationStatus {

    RECEBIDA {
        @Override
        public Set<NotificationStatus> allowedNextStates() {
            return Set.of(EM_PROCESSAMENTO);
        }
    },

    EM_PROCESSAMENTO {
        @Override
        public Set<NotificationStatus> allowedNextStates() {
            return Set.of(ENTREGUE, EM_RETENTATIVA, FALHA_PERMANENTE);
        }
    },

    EM_RETENTATIVA {
        @Override
        public Set<NotificationStatus> allowedNextStates() {
            return Set.of(EM_PROCESSAMENTO);
        }
    },

    ENTREGUE {
        @Override
        public Set<NotificationStatus> allowedNextStates() {
            return Set.of();
        }
    },

    FALHA_PERMANENTE {
        @Override
        public Set<NotificationStatus> allowedNextStates() {
            return Set.of();
        }
    };

    public abstract Set<NotificationStatus> allowedNextStates();

    public boolean canTransitionTo(NotificationStatus target) {
        return target != null && allowedNextStates().contains(target);
    }

    public NotificationStatus transitionTo(NotificationStatus target) {
        if (!canTransitionTo(target)) {
            throw new IllegalStateTransitionException(this, target);
        }
        return target;
    }

    public NotificationStatus replay() {
        if (this != FALHA_PERMANENTE) {
            throw new IllegalStateTransitionException(this, EM_PROCESSAMENTO);
        }
        return EM_PROCESSAMENTO;
    }
}