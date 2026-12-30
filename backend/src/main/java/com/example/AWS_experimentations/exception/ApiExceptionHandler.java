package com.example.AWS_experimentations.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.OffsetDateTime;
import java.util.Map;

@RestControllerAdvice
public class ApiExceptionHandler {

	private static final Logger log = LoggerFactory.getLogger(ApiExceptionHandler.class);

	@ExceptionHandler(ResourceNotFoundException.class)
	public ResponseEntity<Map<String, Object>> notFound(ResourceNotFoundException ex) {
		log.warn("API 404 Not Found: {}", ex.getMessage());
		return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
			"timestamp", OffsetDateTime.now().toString(),
			"error", "Not Found",
			"message", ex.getMessage()
		));
	}

	@ExceptionHandler(BadRequestException.class)
	public ResponseEntity<Map<String, Object>> badRequest(BadRequestException ex) {
		log.warn("API 400 Bad Request: {}", ex.getMessage());
		return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of(
			"timestamp", OffsetDateTime.now().toString(),
			"error", "Bad Request",
			"message", ex.getMessage()
		));
	}

	@ExceptionHandler(MethodArgumentTypeMismatchException.class)
	public ResponseEntity<Map<String, Object>> badType(MethodArgumentTypeMismatchException ex) {
		String message = "Invalid value for parameter '" + ex.getName() + "'";
		log.warn("API 400 Bad Request (type mismatch): param={}, value={}, message={}", ex.getName(), ex.getValue(), ex.getMessage());
		return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of(
			"timestamp", OffsetDateTime.now().toString(),
			"error", "Bad Request",
			"message", message
		));
	}

	@ExceptionHandler(IllegalArgumentException.class)
	public ResponseEntity<Map<String, Object>> illegalArgument(IllegalArgumentException ex) {
		log.warn("API 400 Bad Request (illegal argument): {}", ex.getMessage());
		return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of(
			"timestamp", OffsetDateTime.now().toString(),
			"error", "Bad Request",
			"message", ex.getMessage()
		));
	}
}
