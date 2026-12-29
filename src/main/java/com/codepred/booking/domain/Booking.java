package com.codepred.booking.domain;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;

@Entity
@Table(name = "bookings", indexes = @Index(name = "idx_bookings_room_name", columnList = "room_name"))
public class Booking {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, length = 100)
	private String roomName;

	@Column(nullable = false, length = 100)
	private String firstName;

	@Column(nullable = false, length = 100)
	private String lastName;

	@Column(nullable = false)
	private LocalDateTime startTime;

	@Column(nullable = false)
	private LocalDateTime endTime;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private BookingStatus status;

	protected Booking() {
	}

	public Booking(String roomName, String firstName, String lastName, LocalDateTime startTime,
			LocalDateTime endTime) {
		this.roomName = roomName;
		this.firstName = firstName;
		this.lastName = lastName;
		this.startTime = startTime;
		this.endTime = endTime;
		this.status = BookingStatus.ACTIVE;
	}

	public void cancel() {
		this.status = BookingStatus.CANCELLED;
	}

	public Long getId() {
		return id;
	}

	public String getRoomName() {
		return roomName;
	}

	public String getFirstName() {
		return firstName;
	}

	public String getLastName() {
		return lastName;
	}

	public LocalDateTime getStartTime() {
		return startTime;
	}

	public LocalDateTime getEndTime() {
		return endTime;
	}

	public BookingStatus getStatus() {
		return status;
	}

}
