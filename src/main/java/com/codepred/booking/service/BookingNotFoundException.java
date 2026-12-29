package com.codepred.booking.service;

public class BookingNotFoundException extends RuntimeException {

	public BookingNotFoundException(Long id) {
		super("Nie znaleziono rezerwacji o ID " + id);
	}

}
