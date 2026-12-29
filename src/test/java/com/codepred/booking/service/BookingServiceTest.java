package com.codepred.booking.service;

import java.time.LocalDateTime;
import java.time.LocalTime;

import com.codepred.booking.domain.Booking;
import com.codepred.booking.domain.BookingStatus;
import com.codepred.booking.repository.BookingRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
class BookingServiceTest {

	private static final String ROOM_A = "Room A";

	private static final String ROOM_B = "Room B";

	@Autowired
	private BookingService service;

	@Autowired
	private BookingRepository repository;

	@BeforeEach
	void cleanTable() {
		repository.deleteAll();
	}

	@Test
	void createPersistsActiveBooking() {
		Booking created = service.create(ROOM_A, "Jan", "Kowalski", at("10:00"), at("11:00"));

		assertThat(created.getId()).isNotNull();
		assertThat(repository.count()).isEqualTo(1);
		Booking saved = repository.findById(created.getId()).orElseThrow();
		assertThat(saved.getStatus()).isEqualTo(BookingStatus.ACTIVE);
		assertThat(saved.getRoomName()).isEqualTo(ROOM_A);
		assertThat(saved.getFirstName()).isEqualTo("Jan");
		assertThat(saved.getLastName()).isEqualTo("Kowalski");
		assertThat(saved.getStartTime()).isEqualTo(at("10:00"));
		assertThat(saved.getEndTime()).isEqualTo(at("11:00"));
	}

	@ParameterizedTest(name = "end time {0} for start time 10:00")
	@CsvSource({ "10:00", "09:00" })
	void createRejectsEndTimeNotAfterStartTime(String end) {
		assertThatThrownBy(() -> book(ROOM_A, "10:00", end)).isInstanceOf(InvalidBookingException.class)
			.hasMessageContaining("Data zakończenia");
		assertThat(repository.count()).isZero();
	}

	@ParameterizedTest(name = "{0}: {1}-{2}")
	@CsvSource({
			"overlaps on the left, 09:00, 11:00",
			"overlaps on the right, 11:00, 13:00",
			"is contained in existing, 10:30, 11:30",
			"contains existing, 09:00, 13:00" })
	void createRejectsOverlappingBooking(String description, String start, String end) {
		book(ROOM_A, "10:00", "12:00");

		assertThatThrownBy(() -> book(ROOM_A, start, end)).isInstanceOf(BookingConflictException.class)
			.hasMessageContaining(ROOM_A);
		assertThat(repository.count()).isEqualTo(1);
	}

	@Test
	void createAllowsBookingStartingWhenPreviousEnds() {
		book(ROOM_A, "10:00", "11:00");

		assertThat(book(ROOM_A, "11:00", "12:00").getId()).isNotNull();
	}

	@Test
	void createAllowsBookingEndingWhenNextStarts() {
		book(ROOM_A, "11:00", "12:00");

		assertThat(book(ROOM_A, "10:00", "11:00").getId()).isNotNull();
	}

	@Test
	void createRejectsBookingEndingAfterNextStarts() {
		book(ROOM_A, "10:00", "11:00");

		assertThatThrownBy(() -> book(ROOM_A, "09:00", "10:30")).isInstanceOf(BookingConflictException.class);
	}

	@Test
	void createAllowsSameTimeInDifferentRoom() {
		book(ROOM_A, "10:00", "11:00");

		assertThat(book(ROOM_B, "10:00", "11:00").getId()).isNotNull();
	}

	@Test
	void cancelledSlotBecomesAvailableAgain() {
		Booking cancelled = book(ROOM_A, "10:00", "11:00");
		service.cancel(cancelled.getId());

		Booking rebooked = book(ROOM_A, "10:00", "11:00");

		assertThat(rebooked.getId()).isNotEqualTo(cancelled.getId());
		assertThat(rebooked.getStatus()).isEqualTo(BookingStatus.ACTIVE);
	}

	@Test
	void cancelTwiceLeavesBookingCancelled() {
		Long id = book(ROOM_A, "10:00", "11:00").getId();
		service.cancel(id);
		assertThat(service.getById(id).getStatus()).isEqualTo(BookingStatus.CANCELLED);

		assertThatCode(() -> service.cancel(id)).doesNotThrowAnyException();
		assertThat(service.getById(id).getStatus()).isEqualTo(BookingStatus.CANCELLED);
	}

	@Test
	void getByIdThrowsWhenBookingDoesNotExist() {
		assertThatThrownBy(() -> service.getById(999_999L)).isInstanceOf(BookingNotFoundException.class)
			.hasMessageContaining("999999");
	}

	@Test
	void findAllFiltersByRoomAndSortsByStartTime() {
		Long aLate = book(ROOM_A, "14:00", "15:00").getId();
		Long bMiddle = book(ROOM_B, "12:00", "13:00").getId();
		Long aEarly = book(ROOM_A, "10:00", "11:00").getId();

		assertThat(service.findAll(null)).extracting(Booking::getId).containsExactly(aEarly, bMiddle, aLate);
		assertThat(service.findAll("")).extracting(Booking::getId).containsExactly(aEarly, bMiddle, aLate);
		assertThat(service.findAll(ROOM_A)).extracting(Booking::getId).containsExactly(aEarly, aLate);
	}

	private Booking book(String roomName, String start, String end) {
		return service.create(roomName, "Jan", "Kowalski", at(start), at(end));
	}

	private static LocalDateTime at(String time) {
		return LocalDateTime.of(2030, 1, 15, 0, 0).with(LocalTime.parse(time));
	}

}
