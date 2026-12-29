package com.codepred.booking.service;

public class BookingConflictException extends RuntimeException {

	public BookingConflictException(String roomName) {
		super("Sala '" + roomName + "' jest już zarezerwowana w podanym terminie");
	}

}
