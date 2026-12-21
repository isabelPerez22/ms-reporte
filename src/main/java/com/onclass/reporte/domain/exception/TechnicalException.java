package com.onclass.reporte.domain.exception;

import com.onclass.reporte.domain.enums.TechnicalMessage;
import lombok.Getter;

@Getter
public class TechnicalException extends RuntimeException {

    private final transient TechnicalMessage technicalMessage;

    public TechnicalException(TechnicalMessage technicalMessage) {
        super(technicalMessage.getMessage());
        this.technicalMessage = technicalMessage;
    }

    public TechnicalException(TechnicalMessage technicalMessage, Throwable cause) {
        super(technicalMessage.getMessage(), cause);
        this.technicalMessage = technicalMessage;
    }
}
