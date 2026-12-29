package com.codepred.booking.web;

import java.time.LocalDateTime;

import com.codepred.booking.domain.Booking;
import com.codepred.booking.domain.BookingStatus;
import com.codepred.booking.repository.BookingRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class BookingControllerTest {

	private static final String BOOKINGS = "/api/bookings";

	private static final String ROOM_A = "Sala A";

	private static final String ROOM_B = "Sala B";

	private static final String TEN = "2027-01-15T10:00:00";

	private static final String ELEVEN = "2027-01-15T11:00:00";

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private BookingRepository repository;

	@BeforeEach
	void cleanTable() {
		repository.deleteAll();
	}

	@Test
	void createReturnsCreatedActiveBooking() throws Exception {
		ResultActions result = postBooking(bookingJson(ROOM_A, TEN, ELEVEN));

		assertThat(repository.findAll()).hasSize(1);
		Long id = repository.findAll().get(0).getId();
		result.andExpect(status().isCreated())
			.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
			.andExpect(jsonPath("$.id").value(id))
			.andExpect(jsonPath("$.roomName").value(ROOM_A))
			.andExpect(jsonPath("$.firstName").value("Jan"))
			.andExpect(jsonPath("$.lastName").value("Kowalski"))
			.andExpect(jsonPath("$.startTime").value(TEN))
			.andExpect(jsonPath("$.endTime").value(ELEVEN))
			.andExpect(jsonPath("$.status").value("ACTIVE"));
	}

	@Test
	void createWithBlankFieldsReturnsErrorPerField() throws Exception {
		String body = """
				{"roomName": "", "firstName": "", "lastName": "Kowalski", "startTime": "%s", "endTime": "%s"}
				""".formatted(TEN, ELEVEN);

		expectProblem(postBooking(body), HttpStatus.BAD_REQUEST)
			.andExpect(jsonPath("$.errors.keys()", containsInAnyOrder("roomName", "firstName")))
			.andExpect(jsonPath("$.errors.roomName").value("Nazwa sali jest wymagana"))
			.andExpect(jsonPath("$.errors.firstName").value("Imię jest wymagane"));
		assertThat(repository.count()).isZero();
	}

	@Test
	void createWithoutStartTimeReturnsBadRequest() throws Exception {
		String body = """
				{"roomName": "Sala A", "firstName": "Jan", "lastName": "Kowalski", "endTime": "%s"}
				""".formatted(ELEVEN);

		expectProblem(postBooking(body), HttpStatus.BAD_REQUEST)
			.andExpect(jsonPath("$.errors.startTime").value("Data rozpoczęcia jest wymagana"));
	}

	@Test
	void createWithEndBeforeStartReturnsBadRequest() throws Exception {
		expectProblem(postBooking(bookingJson(ROOM_A, ELEVEN, TEN)), HttpStatus.BAD_REQUEST)
			.andExpect(jsonPath("$.title").value("Nieprawidłowa rezerwacja"));
	}

	@Test
	void createOverlappingInSameRoomReturnsConflict() throws Exception {
		saveBooking(ROOM_A, TEN, ELEVEN);

		expectProblem(postBooking(bookingJson(ROOM_A, "2027-01-15T10:30:00", "2027-01-15T11:30:00")),
				HttpStatus.CONFLICT)
			.andExpect(jsonPath("$.title").value("Konflikt rezerwacji"));
		assertThat(repository.count()).isEqualTo(1);
	}

	@Test
	void createSameTimeInDifferentRoomReturnsCreated() throws Exception {
		saveBooking(ROOM_A, TEN, ELEVEN);

		postBooking(bookingJson(ROOM_B, TEN, ELEVEN)).andExpect(status().isCreated())
			.andExpect(jsonPath("$.roomName").value(ROOM_B));
	}

	@Test
	void createWithInvalidDateReturnsBadRequest() throws Exception {
		expectProblem(postBooking(bookingJson(ROOM_A, "2027-13-45T10:00:00", ELEVEN)), HttpStatus.BAD_REQUEST)
			.andExpect(jsonPath("$.title").value("Nieprawidłowe dane wejściowe"));
	}

	@Test
	void getByIdReturnsBooking() throws Exception {
		Long id = saveBooking(ROOM_A, TEN, ELEVEN).getId();

		mockMvc.perform(get(BOOKINGS + "/{id}", id))
			.andExpect(status().isOk())
			.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
			.andExpect(jsonPath("$.id").value(id))
			.andExpect(jsonPath("$.roomName").value(ROOM_A));
	}

	@Test
	void getByUnknownIdReturnsNotFound() throws Exception {
		expectProblem(mockMvc.perform(get(BOOKINGS + "/999999")), HttpStatus.NOT_FOUND)
			.andExpect(jsonPath("$.title").value("Nie znaleziono"));
	}

	@Test
	void getByNonNumericIdReturnsBadRequest() throws Exception {
		expectProblem(mockMvc.perform(get(BOOKINGS + "/abc")), HttpStatus.BAD_REQUEST);
	}

	@Test
	void cancelFreesTheSlot() throws Exception {
		Long id = saveBooking(ROOM_A, TEN, ELEVEN).getId();

		mockMvc.perform(post(BOOKINGS + "/{id}/cancel", id))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.id").value(id))
			.andExpect(jsonPath("$.status").value("CANCELLED"));
		assertThat(repository.findById(id).orElseThrow().getStatus()).isEqualTo(BookingStatus.CANCELLED);

		postBooking(bookingJson(ROOM_A, TEN, ELEVEN)).andExpect(status().isCreated());
	}

	@Test
	void listReturnsAllBookingsOrOnlyGivenRoom() throws Exception {
		saveBooking(ROOM_B, TEN, ELEVEN);
		saveBooking(ROOM_A, ELEVEN, "2027-01-15T12:00:00");

		mockMvc.perform(get(BOOKINGS))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$[*].roomName", contains(ROOM_B, ROOM_A)));

		mockMvc.perform(get(BOOKINGS).param("roomName", ROOM_A))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$[*].roomName", contains(ROOM_A)));
	}

	@Test
	void unknownPathReturnsNotFound() throws Exception {
		expectProblem(mockMvc.perform(get("/nieistnieje")), HttpStatus.NOT_FOUND)
			.andExpect(jsonPath("$.detail").value("Nie ma takiego adresu: /nieistnieje"));
	}

	@Test
	void unsupportedMethodReturnsMethodNotAllowed() throws Exception {
		expectProblem(mockMvc.perform(delete(BOOKINGS + "/1")), HttpStatus.METHOD_NOT_ALLOWED)
			.andExpect(jsonPath("$.title").value("Metoda niedozwolona"));
	}

	@Test
	void unsupportedContentTypeReturnsUnsupportedMediaType() throws Exception {
		expectProblem(
				mockMvc.perform(post(BOOKINGS).contentType(MediaType.TEXT_PLAIN)
					.content(bookingJson(ROOM_A, TEN, ELEVEN))),
				HttpStatus.UNSUPPORTED_MEDIA_TYPE)
			.andExpect(jsonPath("$.title").value("Nieobsługiwany typ treści"));
	}

	private ResultActions postBooking(String body) throws Exception {
		return mockMvc.perform(post(BOOKINGS).contentType(MediaType.APPLICATION_JSON).content(body));
	}

	private static ResultActions expectProblem(ResultActions result, HttpStatus expected) throws Exception {
		return result.andExpect(status().is(expected.value()))
			.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
			.andExpect(jsonPath("$.status").value(expected.value()));
	}

	private Booking saveBooking(String roomName, String start, String end) {
		return repository
			.save(new Booking(roomName, "Jan", "Kowalski", LocalDateTime.parse(start), LocalDateTime.parse(end)));
	}

	private static String bookingJson(String roomName, String start, String end) {
		return """
				{"roomName": "%s", "firstName": "Jan", "lastName": "Kowalski", "startTime": "%s", "endTime": "%s"}
				""".formatted(roomName, start, end);
	}

}
