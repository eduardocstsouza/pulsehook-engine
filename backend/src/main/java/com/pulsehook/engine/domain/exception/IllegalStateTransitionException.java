package com.pulsehook.engine.domain.exception;
import com.pulsehook.engine.domain.enums.NotificationStatus;

public class IllegalStateTransitionException extends RuntimeException{

    public IllegalStateTransitionException(NotificationStatus current, NotificationStatus target){
        super(String.format("Transição de estado proibida: não é possível mover de [%s] para [%s].", current, target));
    }
}
