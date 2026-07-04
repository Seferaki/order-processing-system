package com.example.order_processing_system.exception;

import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice // 1. Маркер глобального перехватчика
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class) // 2. Какое именно исключение ловим
    public ResponseEntity<Map<String, String>> handleValidationExceptions(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();

        // Перебираем все ошибки валидации, которые нашёл Spring
        ex.getBindingResult().getAllErrors().forEach((error) -> {
            String fieldName = ((FieldError) error).getField(); // Имя кривого поля (например, "email")
            String errorMessage = error.getDefaultMessage();    // Наш текст из аннотации (message = "...")

            errors.put(fieldName, errorMessage); // Складываем в карту-результат
        });

        // Возвращаем эту карту клиенту со статусом 400
        return ResponseEntity.badRequest().body(errors);
    }

    @ExceptionHandler(IllegalArgumentException.class) // Ловим ошибку незаконного аргумента
    public ResponseEntity<Map<String, String>> handleNotFoundException(IllegalArgumentException ex) {
        Map<String, String> error = new HashMap<>();
        error.put("error", ex.getMessage()); // Кладем сообщение, которое мы написали в сервисе

        // Возвращаем статус 404 NOT FOUND вместо 400 или 500!
        return org.springframework.http.ResponseEntity.status(org.springframework.http.HttpStatus.NOT_FOUND).body(error);
    }
}