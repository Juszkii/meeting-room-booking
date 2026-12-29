package com.codepred.booking.web;

import java.util.LinkedHashMap;
import java.util.Map;

import com.codepred.booking.service.BookingConflictException;
import com.codepred.booking.service.BookingNotFoundException;
import com.codepred.booking.service.InvalidBookingException;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@RestControllerAdvice
public class GlobalExceptionHandler {

	private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

	private static final String INVALID_INPUT_TITLE = "Nieprawidłowe dane wejściowe";

	@ExceptionHandler
	public ProblemDetail handleNotFound(BookingNotFoundException ex) {
		return problem(HttpStatus.NOT_FOUND, "Nie znaleziono", ex.getMessage());
	}

	@ExceptionHandler
	public ProblemDetail handleConflict(BookingConflictException ex) {
		return problem(HttpStatus.CONFLICT, "Konflikt rezerwacji", ex.getMessage());
	}

	@ExceptionHandler
	public ProblemDetail handleInvalidBooking(InvalidBookingException ex) {
		return problem(HttpStatus.BAD_REQUEST, "Nieprawidłowa rezerwacja", ex.getMessage());
	}

	@ExceptionHandler
	public ProblemDetail handleValidation(MethodArgumentNotValidException ex) {
		Map<String, String> errors = new LinkedHashMap<>();
		ex.getBindingResult()
			.getFieldErrors()
			.forEach(error -> errors.putIfAbsent(error.getField(), error.getDefaultMessage()));
		ProblemDetail problem = problem(HttpStatus.BAD_REQUEST, INVALID_INPUT_TITLE,
				"Co najmniej jedno pole ma nieprawidłową wartość");
		problem.setProperty("errors", errors);
		return problem;
	}

	@ExceptionHandler
	public ProblemDetail handleUnreadableBody(HttpMessageNotReadableException ex) {
		return problem(HttpStatus.BAD_REQUEST, INVALID_INPUT_TITLE,
				"Nie można odczytać treści żądania. Sprawdź poprawność JSON oraz format dat: "
						+ "ISO 8601, np. 2027-01-15T10:00:00");
	}

	@ExceptionHandler
	public ProblemDetail handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
		return problem(HttpStatus.BAD_REQUEST, INVALID_INPUT_TITLE,
				"Nieprawidłowa wartość parametru '" + ex.getName() + "'");
	}

	@ExceptionHandler
	public ProblemDetail handleUnknownPath(NoResourceFoundException ex, HttpServletRequest request) {
		return problem(HttpStatus.NOT_FOUND, "Nie znaleziono", "Nie ma takiego adresu: " + request.getRequestURI());
	}

	// The exception headers carry "Allow" (405) and "Accept" (415), so they are passed on.
	@ExceptionHandler
	public ResponseEntity<ProblemDetail> handleMethodNotSupported(HttpRequestMethodNotSupportedException ex) {
		ProblemDetail problem = problem(HttpStatus.METHOD_NOT_ALLOWED, "Metoda niedozwolona",
				"Metoda " + ex.getMethod() + " nie jest obsługiwana dla tego adresu");
		return ResponseEntity.status(problem.getStatus()).headers(ex.getHeaders()).body(problem);
	}

	@ExceptionHandler
	public ResponseEntity<ProblemDetail> handleMediaTypeNotSupported(HttpMediaTypeNotSupportedException ex) {
		ProblemDetail problem = problem(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "Nieobsługiwany typ treści",
				"Wymagany typ treści to application/json");
		return ResponseEntity.status(problem.getStatus()).headers(ex.getHeaders()).body(problem);
	}

	/**
	 * Fallback for unexpected errors. Spring picks the most specific handler, so exceptions
	 * handled above never get here. Other Spring MVC exceptions that carry their own HTTP
	 * status (e.g. 406) are rethrown, which leaves them to Spring's default handling.
	 */
	@ExceptionHandler(Exception.class)
	public ProblemDetail handleUnexpected(Exception ex) throws Exception {
		if (ex instanceof ErrorResponse) {
			throw ex;
		}
		log.error("Unexpected error while handling request", ex);
		return problem(HttpStatus.INTERNAL_SERVER_ERROR, "Błąd serwera",
				"Wystąpił nieoczekiwany błąd. Spróbuj ponownie później.");
	}

	private static ProblemDetail problem(HttpStatus status, String title, String detail) {
		ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
		problem.setTitle(title);
		return problem;
	}

}
