package com.example.buenmate.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.converter.HttpMessageNotReadableException;

import java.time.Instant;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(RecursoNoEncontradoException.class)
    public ResponseEntity<ApiError> handleNoEncontrado(
            RecursoNoEncontradoException ex,
            HttpServletRequest request) {
        return respuesta(HttpStatus.NOT_FOUND, ex.getMessage(), request);
    }

    @ExceptionHandler({
            StockInsuficienteException.class,
            ProductoNoDisponibleException.class,
            RecursoDuplicadoException.class
    })
    public ResponseEntity<ApiError> handleConflicto(
            RuntimeException ex,
            HttpServletRequest request) {
        return respuesta(HttpStatus.CONFLICT, ex.getMessage(), request);
    }

    @ExceptionHandler(SolicitudInvalidaException.class)
    public ResponseEntity<ApiError> handleSolicitudInvalida(
            SolicitudInvalidaException ex,
            HttpServletRequest request) {
        return respuesta(HttpStatus.BAD_REQUEST, ex.getMessage(), request);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleValidacion(
            MethodArgumentNotValidException ex,
            HttpServletRequest request) {
        String mensaje = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .findFirst()
                .orElse("La solicitud contiene datos inválidos");

        return respuesta(HttpStatus.BAD_REQUEST, mensaje, request);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiError> handleJsonInvalido(
            HttpMessageNotReadableException ex,
            HttpServletRequest request) {
        return respuesta(
                HttpStatus.BAD_REQUEST,
                "El cuerpo de la solicitud no es válido",
                request
        );
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ApiError> handleNoAutenticado(
            AuthenticationException ex,
            HttpServletRequest request) {
        return respuesta(HttpStatus.UNAUTHORIZED, "Credenciales inválidas", request);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiError> handleAccesoDenegado(
            AccessDeniedException ex,
            HttpServletRequest request) {
        return respuesta(
                HttpStatus.FORBIDDEN,
                "No tenés permiso para realizar esta acción",
                request
        );
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ApiError> handleStatusException(
            ResponseStatusException ex,
            HttpServletRequest request) {
        String mensaje = ex.getReason() != null
                ? ex.getReason()
                : "La solicitud no pudo completarse";

        return respuesta(ex.getStatusCode(), mensaje, request);
    }

    @ExceptionHandler(ErrorAlmacenamientoException.class)
    public ResponseEntity<ApiError> handleErrorAlmacenamiento(
            ErrorAlmacenamientoException ex,
            HttpServletRequest request) {
        log.error("No se pudo almacenar un archivo en {}", request.getRequestURI(), ex);
        return respuesta(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "No se pudo almacenar el archivo",
                request
        );
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleErrorInesperado(
            Exception ex,
            HttpServletRequest request) {
        log.error("Error no controlado en {}", request.getRequestURI(), ex);
        return respuesta(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Ocurrió un error interno",
                request
        );
    }

    private ResponseEntity<ApiError> respuesta(
            HttpStatusCode status,
            String message,
            HttpServletRequest request) {
        ApiError error = new ApiError(
                Instant.now(),
                status.value(),
                message,
                request.getRequestURI()
        );

        return ResponseEntity.status(status).body(error);
    }

    public record ApiError(Instant fecha, int status, String message, String ruta) {
    }
}
