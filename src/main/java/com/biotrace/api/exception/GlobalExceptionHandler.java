package com.biotrace.api.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Captura las excepciones de toda la aplicación y las convierte
 * en respuestas HTTP con sentido.
 *
 * Sin esto, cualquier error devolvería un 500 con un stacktrace.
 * Centralizarlo aquí evita repetir try/catch en cada controller.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Se lanza cuando un id no existe. Devuelve 404 en vez de 500.
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> handleNotFound(IllegalArgumentException ex) {
        Map<String, Object> body = new HashMap<>();
        body.put("timestamp", LocalDateTime.now());
        body.put("status", HttpStatus.NOT_FOUND.value());
        body.put("message", ex.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(body);
    }

    /**
     * Se lanza cuando falla una validación de @Valid.
     * Devuelve 400 con el detalle de qué campo falló y por qué.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidation(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();

        // Recorre los errores de validación y los mapea campo → mensaje
        ex.getBindingResult().getFieldErrors().forEach(error ->
                errors.put(error.getField(), error.getDefaultMessage()));

        Map<String, Object> body = new HashMap<>();
        body.put("timestamp", LocalDateTime.now());
        body.put("status", HttpStatus.BAD_REQUEST.value());
        body.put("errors", errors);
        return ResponseEntity.badRequest().body(body);
    }
    /**
     * Red de seguridad: cualquier excepción no contemplada arriba.
     *
     * Sin este handler, la excepción llega a Tomcat, que reenvía a /error.
     * Ese reenvío vuelve a pasar por la cadena de seguridad y, al ser
     * sesión STATELESS, llega sin autenticar: el resultado es un 401
     * engañoso en lugar del 500 real.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleUnexpected(Exception ex) {
        Map<String, Object> body = new HashMap<>();
        body.put("timestamp", LocalDateTime.now());
        body.put("status", HttpStatus.INTERNAL_SERVER_ERROR.value());
        body.put("message", "Error interno del servidor");
        // El detalle solo al log, nunca al cliente: un stacktrace expone
        // estructura interna que puede servir a un atacante
        body.put("error", ex.getClass().getSimpleName());
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(body);
    }
}