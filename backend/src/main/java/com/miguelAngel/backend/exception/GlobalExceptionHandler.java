package com.miguelAngel.backend.exception;

import com.miguelAngel.backend.common.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {
  @ExceptionHandler(AuthenticationException.class)
  public ResponseEntity<ErrorResponse> handleAuthentication(AuthenticationException exception,
          HttpServletRequest request
  ) {
    ErrorResponse error = new ErrorResponse(
            LocalDateTime.now(),
            request.getRequestURI(),
            "Unauthorized",
            "Usuario o contraseña incorrectos"
    );

    return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException exception,
          HttpServletRequest request
  ) {
    String message = exception.getBindingResult()
            .getFieldErrors()
            .stream()
            .map(error ->
                    error.getField() + ": "
                            + error.getDefaultMessage()
            )
            .collect(Collectors.joining(", "));

    ErrorResponse error = new ErrorResponse(
            LocalDateTime.now(),
            request.getRequestURI(),
            "Bad Request",
            message
    );

    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
  }
}
