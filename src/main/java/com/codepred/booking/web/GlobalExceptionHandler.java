package com.codepred.booking.web;

import java.util.LinkedHashMap;
import java.util.Map;

import com.codepred.booking.service.BookingConflictException;
import com.codepred.booking.service.BookingNotFoundException;
import com.codepred.booking.service.InvalidBookingException;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
public class GlobalExceptionHandler {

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

	private static ProblemDetail problem(HttpStatus status, String title, String detail) {
		ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
		problem.setTitle(title);
		return problem;
	}

}
