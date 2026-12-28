package ro.zizicu.nwbase.web;

import java.util.stream.Collectors;

import lombok.extern.slf4j.Slf4j;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import ro.zizicu.nwbase.exceptions.EntityAlreadyExistsException;
import ro.zizicu.nwbase.exceptions.EntityNotFoundException;

/**
 * Maps the errors common to all services to HTTP status codes.
 * It runs before a service's own handler that has no {@code @Order}, so that a catch-all
 * {@code Exception} handler there doesn't hide these. To override a mapping, give the
 * service's handler a higher precedence, such as {@code @Order(0)}.
 */
@Slf4j
@RestControllerAdvice
@Order(Ordered.LOWEST_PRECEDENCE - 100)
public class BaseExceptionHandler {

	@ExceptionHandler(EntityNotFoundException.class)
	public ResponseEntity<ErrorResponse> handleNotFound(EntityNotFoundException ex) {
		return respond(HttpStatus.NOT_FOUND, ex.getMessage());
	}

	@ExceptionHandler(EntityAlreadyExistsException.class)
	public ResponseEntity<ErrorResponse> handleAlreadyExists(EntityAlreadyExistsException ex) {
		return respond(HttpStatus.CONFLICT, ex.getMessage());
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ErrorResponse> handleInvalid(MethodArgumentNotValidException ex) {
		String message = ex.getBindingResult().getFieldErrors().stream()
				.map(e -> e.getField() + ": " + e.getDefaultMessage())
				.sorted()
				.collect(Collectors.joining(", "));
		return respond(HttpStatus.BAD_REQUEST, message);
	}

	/** For example, deleting a row that other rows still refer to. */
	@ExceptionHandler(DataIntegrityViolationException.class)
	public ResponseEntity<ErrorResponse> handleDataIntegrity(DataIntegrityViolationException ex) {
		log.warn("data integrity violation", ex);
		return respond(HttpStatus.CONFLICT, "the request conflicts with existing data");
	}

	private static ResponseEntity<ErrorResponse> respond(HttpStatus status, String message) {
		return ResponseEntity.status(status).body(new ErrorResponse(status.value(), message));
	}
}
