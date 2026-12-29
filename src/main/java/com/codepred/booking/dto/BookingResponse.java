package com.codepred.booking.dto;

import java.time.LocalDateTime;

import com.codepred.booking.domain.Booking;
import com.codepred.booking.domain.BookingStatus;

public record BookingResponse(
		Long id,
		String roomName,
		String firstName,
		String lastName,
		LocalDateTime startTime,
		LocalDateTime endTime,
		BookingStatus status) {

	public static BookingResponse from(Booking booking) {
		return new BookingResponse(booking.getId(), booking.getRoomName(), booking.getFirstName(),
				booking.getLastName(), booking.getStartTime(), booking.getEndTime(), booking.getStatus());
	}

}
