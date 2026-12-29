package com.codepred.booking.repository;

import java.time.LocalDateTime;
import java.util.List;

import com.codepred.booking.domain.Booking;
import com.codepred.booking.domain.BookingStatus;

import org.springframework.data.jpa.repository.JpaRepository;

public interface BookingRepository extends JpaRepository<Booking, Long> {

	/**
	 * Checks whether a booking of the given room and status overlaps the requested
	 * interval, i.e. {@code existing.startTime < newEnd} and
	 * {@code existing.endTime > newStart}. Pass {@link BookingStatus#ACTIVE} to detect
	 * conflicts, so that cancelled bookings are ignored.
	 * <p>
	 * Both comparisons are strict, so adjacent intervals do not conflict: a booking may
	 * start exactly when another one ends, and end exactly when another one starts.
	 * <p>
	 * Note the argument order: the end of the new interval comes before its start.
	 * @param roomName name of the room to check
	 * @param status status of the existing bookings to consider
	 * @param newEnd end of the requested interval
	 * @param newStart start of the requested interval
	 * @return {@code true} if an overlapping booking exists
	 */
	boolean existsByRoomNameAndStatusAndStartTimeLessThanAndEndTimeGreaterThan(String roomName, BookingStatus status,
			LocalDateTime newEnd, LocalDateTime newStart);

	List<Booking> findAllByOrderByStartTimeAsc();

	List<Booking> findByRoomNameOrderByStartTimeAsc(String roomName);

}
