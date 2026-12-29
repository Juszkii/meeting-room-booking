package com.codepred.booking.dto;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateBookingRequest(
		@NotBlank(message = "Nazwa sali jest wymagana")
		@Size(max = 100, message = "Nazwa sali może mieć maksymalnie 100 znaków")
		String roomName,

		@NotBlank(message = "Imię jest wymagane")
		@Size(max = 100, message = "Imię może mieć maksymalnie 100 znaków")
		String firstName,

		@NotBlank(message = "Nazwisko jest wymagane")
		@Size(max = 100, message = "Nazwisko może mieć maksymalnie 100 znaków")
		String lastName,

		@NotNull(message = "Data rozpoczęcia jest wymagana")
		LocalDateTime startTime,

		@NotNull(message = "Data zakończenia jest wymagana")
		LocalDateTime endTime) {
}
