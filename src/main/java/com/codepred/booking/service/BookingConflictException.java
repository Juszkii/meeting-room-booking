package com.codepred.booking.service;

public class BookingConflictException extends RuntimeException {

	public BookingConflictException(String roomName) {
		super("Room '" + roomName + "' is already booked in the requested time range");
	}

}
