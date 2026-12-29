package com.codepred.booking.web;

import java.util.List;

import com.codepred.booking.dto.BookingResponse;
import com.codepred.booking.dto.CreateBookingRequest;
import com.codepred.booking.service.BookingService;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

	private final BookingService bookingService;

	public BookingController(BookingService bookingService) {
		this.bookingService = bookingService;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public BookingResponse create(@Valid @RequestBody CreateBookingRequest request) {
		return BookingResponse.from(bookingService.create(request.roomName(), request.firstName(), request.lastName(),
				request.startTime(), request.endTime()));
	}

	@GetMapping
	public List<BookingResponse> findAll(@RequestParam(required = false) String roomName) {
		return bookingService.findAll(roomName).stream().map(BookingResponse::from).toList();
	}

	@GetMapping("/{id}")
	public BookingResponse getById(@PathVariable Long id) {
		return BookingResponse.from(bookingService.getById(id));
	}

	@PostMapping("/{id}/cancel")
	public BookingResponse cancel(@PathVariable Long id) {
		return BookingResponse.from(bookingService.cancel(id));
	}

}
