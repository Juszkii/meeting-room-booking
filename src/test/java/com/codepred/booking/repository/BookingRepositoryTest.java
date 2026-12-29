package com.codepred.booking.repository;

import java.time.LocalDateTime;

import com.codepred.booking.domain.Booking;
import com.codepred.booking.domain.BookingStatus;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class BookingRepositoryTest {

	private static final String ROOM = "Room A";

	private static final LocalDateTime START = LocalDateTime.of(2030, 1, 15, 10, 0);

	private static final LocalDateTime END = START.plusHours(2);

	@Autowired
	private BookingRepository repository;

	private Booking existing;

	@BeforeEach
	void setUp() {
		existing = repository.saveAndFlush(new Booking(ROOM, "Jan", "Kowalski", START, END));
	}

	@Test
	void overlappingIntervalInSameRoomConflicts() {
		assertThat(hasConflict(ROOM, START.plusHours(1), END.plusHours(1))).isTrue();
	}

	@Test
	void intervalStartingExactlyAtExistingEndDoesNotConflict() {
		assertThat(hasConflict(ROOM, END, END.plusHours(1))).isFalse();
	}

	@Test
	void sameIntervalInDifferentRoomDoesNotConflict() {
		assertThat(hasConflict("Room B", START, END)).isFalse();
	}

	@Test
	void cancelledBookingDoesNotConflict() {
		existing.cancel();
		repository.saveAndFlush(existing);

		assertThat(hasConflict(ROOM, START, END)).isFalse();
	}

	@Test
	void intervalContainedInExistingConflicts() {
		assertThat(hasConflict(ROOM, START.plusMinutes(30), END.minusMinutes(30))).isTrue();
	}

	private boolean hasConflict(String roomName, LocalDateTime newStart, LocalDateTime newEnd) {
		return repository.existsByRoomNameAndStatusAndStartTimeLessThanAndEndTimeGreaterThan(roomName,
				BookingStatus.ACTIVE, newEnd, newStart);
	}

}
