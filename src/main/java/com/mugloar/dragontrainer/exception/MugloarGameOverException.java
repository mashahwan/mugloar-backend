package com.mugloar.dragontrainer.exception;

public class MugloarGameOverException extends RuntimeException {
    public MugloarGameOverException(String message) {
        super(message);
    }

    public MugloarGameOverException(String message, Throwable cause) {
        super(message, cause);
    }
}
