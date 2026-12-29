package com.codepred.booking.service;

import java.time.LocalDateTime;
import java.util.List;

import com.codepred.booking.domain.Booking;
import com.codepred.booking.domain.BookingStatus;
import com.codepred.booking.repository.BookingRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class BookingService {

	private final BookingRepository bookingRepository;

	public BookingService(BookingRepository bookingRepository) {
		this.bookingRepository = bookingRepository;
	}

	@Transactional
	public Booking create(String roomName, String firstName, String lastName, LocalDateTime startTime,
			LocalDateTime endTime) {
		if (!endTime.isAfter(startTime)) {
			throw new InvalidBookingException("Data zakończenia musi być późniejsza niż data rozpoczęcia");
		}
		// The repository method takes the end of the new interval before its start.
		if (bookingRepository.existsByRoomNameAndStatusAndStartTimeLessThanAndEndTimeGreaterThan(roomName,
				BookingStatus.ACTIVE, endTime, startTime)) {
			throw new BookingConflictException(roomName);
		}
		return bookingRepository.save(new Booking(roomName, firstName, lastName, startTime, endTime));
	}

	public Booking getById(Long id) {
		return bookingRepository.findById(id).orElseThrow(() -> new BookingNotFoundException(id));
	}

	public List<Booking> findAll(String roomName) {
		if (roomName == null || roomName.isBlank()) {
			return bookingRepository.findAllByOrderByStartTimeAsc();
		}
		return bookingRepository.findByRoomNameOrderByStartTimeAsc(roomName);
	}

	@Transactional
	public Booking cancel(Long id) {
		Booking booking = getById(id);
		booking.cancel();
		return booking;
	}

}
