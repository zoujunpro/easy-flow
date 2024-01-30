package com.easyflow.engine.exception;

public class EasyFlowException extends RuntimeException {


    public EasyFlowException() {
        super();
    }

    public EasyFlowException(String message) {
        super(message);
    }

    public EasyFlowException(String message, Throwable cause) {
        super(message, cause);
    }

    public EasyFlowException(Throwable cause) {
        super(cause);
    }
}
