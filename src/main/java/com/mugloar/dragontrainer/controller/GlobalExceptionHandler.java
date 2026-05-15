package com.mugloar.dragontrainer.controller;

import com.mugloar.dragontrainer.dto.ErrorResponse;
import com.mugloar.dragontrainer.exception.GameStateException;
import com.mugloar.dragontrainer.exception.MugloarApiException;
import com.mugloar.dragontrainer.exception.MugloarGameOverException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.util.Objects;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(GameStateException.class)
    public ResponseEntity<ErrorResponse> handleGameStateException(GameStateException exception) {
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(ErrorResponse.of(
                        "NO_ACTIVE_GAME",
                        exception.getMessage()
                ));
    }

    @ExceptionHandler(MugloarApiException.class)
    public ResponseEntity<ErrorResponse> handleMugloarApiException(MugloarApiException exception) {
        return ResponseEntity
                .status(HttpStatus.BAD_GATEWAY)
                .body(ErrorResponse.of(
                        "MUGLOAR_API_ERROR",
                        "Failed to communicate with Mugloar helper API."
                ));
    }

    @ExceptionHandler(MugloarGameOverException.class)
    public ResponseEntity<ErrorResponse> handleMugloarGameOverException(MugloarGameOverException exception) {
        return ResponseEntity
                .status(HttpStatus.GONE)
                .body(ErrorResponse.of(
                        "GAME_OVER",
                        exception.getMessage()
                ));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationException(MethodArgumentNotValidException exception) {
        String message = exception.getBindingResult()
                .getFieldErrors()
                .stream()
                .findFirst()
                .map(fieldError -> Objects.requireNonNullElse(
                        fieldError.getDefaultMessage(),
                        "Invalid request body."
                ))
                .orElse("Invalid request body.");

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(ErrorResponse.of(
                        "VALIDATION_ERROR",
                        message
                ));
    }
}