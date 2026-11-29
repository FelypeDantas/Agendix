
package com.felype.Agendix.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.http.converter.HttpMessageNotReadableException;

import org.springframework.validation.FieldError;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger =
            LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // ===== Método auxiliar =====

    private ResponseEntity<ApiError> criarResposta(
            HttpStatus status,
            String error,
            String message,
            Map<String, String> fields
    ) {
        ApiError apiError = new ApiError(
                LocalDateTime.now(),
                status.value(),
                error,
                message,
                fields
        );

        return ResponseEntity.status(status).body(apiError);
    }

    // ===== Recursos não encontrados =====

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiError> notFound(
            ResourceNotFoundException ex
    ) {
        return criarResposta(
                HttpStatus.NOT_FOUND,
                "Not Found",
                ex.getMessage(),
                null
        );
    }

    // ===== Requisições inválidas =====

    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<ApiError> badRequest(
            BadRequestException ex
    ) {
        return criarResposta(
                HttpStatus.BAD_REQUEST,
                "Bad Request",
                ex.getMessage(),
                null
        );
    }

    // ===== Conflitos =====

    @ExceptionHandler(ConflictException.class)
    public ResponseEntity<ApiError> conflict(
            ConflictException ex
    ) {
        return criarResposta(
                HttpStatus.CONFLICT,
                "Conflict",
                ex.getMessage(),
                null
        );
    }

    // ===== Erros de validação =====

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> validationException(
            MethodArgumentNotValidException ex
    ) {
        Map<String, String> fields = new HashMap<>();

        for (FieldError fieldError :
                ex.getBindingResult().getFieldErrors()) {

            fields.put(
                    fieldError.getField(),
                    fieldError.getDefaultMessage()
            );
        }

        return criarResposta(
                HttpStatus.BAD_REQUEST,
                "Validation Failed",
                "Um ou mais campos são inválidos.",
                fields
        );
    }

    // ===== Tipos de parâmetros inválidos =====

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiError> typeMismatch(
            MethodArgumentTypeMismatchException ex
    ) {
        String message = "O parâmetro '" + ex.getName()
                + "' possui um tipo inválido.";

        return criarResposta(
                HttpStatus.BAD_REQUEST,
                "Type Mismatch",
                message,
                null
        );
    }

    // ===== JSON inválido =====

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiError> invalidJson(
            HttpMessageNotReadableException ex
    ) {
        return criarResposta(
                HttpStatus.BAD_REQUEST,
                "Invalid Request Body",
                "O corpo da requisição está ausente ou possui formato inválido.",
                null
        );
    }

    // ===== Erros inesperados =====

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> generic(Exception ex) {

        logger.error("Erro inesperado na aplicação.", ex);

        return criarResposta(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Internal Server Error",
                "Ocorreu um erro interno. Tente novamente mais tarde.",
                null
        );
    }
}
