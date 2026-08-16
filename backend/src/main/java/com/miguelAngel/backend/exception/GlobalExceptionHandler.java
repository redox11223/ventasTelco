package com.miguelAngel.backend.exception;

import com.miguelAngel.backend.common.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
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

  @ExceptionHandler(VentaNoEncontradaException.class)
  public ResponseEntity<ErrorResponse> handleVentaNoEncontrada(
          VentaNoEncontradaException exception,
          HttpServletRequest request
  ) {
    ErrorResponse error = new ErrorResponse(
            LocalDateTime.now(),
            request.getRequestURI(),
            "Not Found",
            exception.getMessage()
    );

    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
  }

  @ExceptionHandler(EstadoVentaInvalidoException.class)
  public ResponseEntity<ErrorResponse> handleEstadoVentaInvalido(
          EstadoVentaInvalidoException exception,
          HttpServletRequest request
  ) {
    ErrorResponse error = new ErrorResponse(
            LocalDateTime.now(),
            request.getRequestURI(),
            "Conflict",
            exception.getMessage()
    );

    return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
  }

  @ExceptionHandler({BindException.class, MethodArgumentTypeMismatchException.class})
  public ResponseEntity<ErrorResponse> handleInvalidParameters(
          Exception exception,
          HttpServletRequest request
  ) {
    ErrorResponse error = new ErrorResponse(
            LocalDateTime.now(),
            request.getRequestURI(),
            "Bad Request",
            "Uno o más parámetros tienen un formato inválido"
    );

    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
  }

  @ExceptionHandler(HttpMessageNotReadableException.class)
  public ResponseEntity<ErrorResponse> handleInvalidBody(
          HttpMessageNotReadableException exception,
          HttpServletRequest request
  ) {
    ErrorResponse error = new ErrorResponse(
            LocalDateTime.now(),
            request.getRequestURI(),
            "Bad Request",
            "El cuerpo de la solicitud contiene un valor o formato inválido"
    );

    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
  }
}
