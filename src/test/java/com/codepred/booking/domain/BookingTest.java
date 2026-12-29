package com.codepred.booking.domain;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

class BookingTest {

	private static final LocalDateTime START = LocalDateTime.of(2030, 1, 15, 10, 0);

	private final Booking booking = new Booking("Room A", "Jan", "Kowalski", START, START.plusHours(1));

	@Test
	void constructorSetsActiveStatus() {
		assertThat(booking.getStatus()).isEqualTo(BookingStatus.ACTIVE);
	}

	@Test
	void cancelChangesStatusToCancelled() {
		booking.cancel();

		assertThat(booking.getStatus()).isEqualTo(BookingStatus.CANCELLED);
	}

	@Test
	void cancelOnCancelledBookingIsIdempotent() {
		booking.cancel();

		assertThatCode(booking::cancel).doesNotThrowAnyException();
		assertThat(booking.getStatus()).isEqualTo(BookingStatus.CANCELLED);
	}

}
