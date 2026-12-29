# Meeting Room Booking API

Backend do rezerwacji sal spotkań. Zadanie rekrutacyjne Codepred, poziom Junior.

## Technologie

- Java 17
- Spring Boot 4.2.1: Spring Web MVC, Spring Data JPA, Bean Validation
- H2 (baza w pamięci)
- Maven (wrapper `./mvnw`)
- JUnit 5, AssertJ, MockMvc

## Uruchomienie

Wymagania: JDK 17.

```bash
# uruchomienie aplikacji (port 8080)
./mvnw spring-boot:run

# testy jedną komendą
./mvnw test
```

Na Windows użyj `mvnw.cmd` zamiast `./mvnw`.

Przykładowe żądania znajdują się w pliku [`requests.http`](requests.http) (IntelliJ albo VS Code z rozszerzeniem REST Client). Uruchamiaj je po kolei na świeżo uruchomionej aplikacji, bo część z nich odwołuje się do ID 1.

## Endpointy

| Metoda | Ścieżka | Opis | Kody odpowiedzi |
|---|---|---|---|
| POST | `/api/bookings` | Utworzenie rezerwacji | 201, 400, 409 |
| GET | `/api/bookings` | Lista rezerwacji, opcjonalnie `?roomName=Sala A` | 200 |
| GET | `/api/bookings/{id}` | Pobranie rezerwacji po ID | 200, 400, 404 |
| POST | `/api/bookings/{id}/cancel` | Anulowanie (status zmienia się na `CANCELLED`) | 200, 404 |

Format dat: ISO-8601 bez strefy, np. `2027-01-15T10:00:00`.

Przykład żądania:

```json
{
  "roomName": "Sala A",
  "firstName": "Anna",
  "lastName": "Kowalska",
  "startTime": "2027-01-15T10:00:00",
  "endTime": "2027-01-15T11:00:00"
}
```

Odpowiedź (201):

```json
{
  "id": 1,
  "roomName": "Sala A",
  "firstName": "Anna",
  "lastName": "Kowalska",
  "startTime": "2027-01-15T10:00:00",
  "endTime": "2027-01-15T11:00:00",
  "status": "ACTIVE"
}
```

## Błędy

Wszystkie błędy zwracane są w formacie RFC 7807 (`application/problem+json`):

- **400**: nieprawidłowe dane, błędny format daty, koniec przed początkiem, nieprawidłowe ID w adresie.
- **404**: rezerwacja nie istnieje albo adres nie istnieje.
- **405**: metoda HTTP niedozwolona dla danego adresu.
- **409**: konflikt terminów w tej samej sali.
- **415**: nieobsługiwany typ treści, wymagany jest `application/json`.
- **500**: nieoczekiwany błąd. Szczegóły trafiają do logu serwera, a klient dostaje ogólny komunikat.

Przykład odpowiedzi przy konflikcie:

```json
{
  "type": "about:blank",
  "title": "Konflikt rezerwacji",
  "status": 409,
  "detail": "Sala 'Sala A' jest już zarezerwowana w podanym terminie"
}
```

Przy błędach walidacji pole `errors` zawiera mapę `pole -> komunikat`.

## Reguły biznesowe

- `endTime` musi być późniejsze niż `startTime` (w przeciwnym razie 400).
- Aktywna rezerwacja nie może nakładać się czasowo na inną aktywną rezerwację tej samej sali (409). Rezerwacja, która kończy się dokładnie wtedy, gdy zaczyna się następna, nie koliduje.
- Rezerwacje `CANCELLED` nie blokują terminu.
- Anulowanie rezerwacji, która już jest anulowana, nie zwraca błędu.

## Struktura projektu

```
src/main/java/com/codepred/booking/
├── BookingApplication.java        punkt wejścia
├── domain/                        encja Booking i enum BookingStatus
├── dto/                           żądania i odpowiedzi API (rekordy)
├── repository/                    BookingRepository (Spring Data JPA, zapytanie o konflikt)
├── service/                       reguły biznesowe i wyjątki domenowe
└── web/                           BookingController i GlobalExceptionHandler (mapowanie na HTTP)

src/test/java/com/codepred/booking/
├── domain/BookingTest.java                   konstruktor i anulowanie
├── repository/BookingRepositoryTest.java     zapytanie o konflikt terminów
├── service/BookingServiceTest.java           reguły biznesowe
├── web/BookingControllerTest.java            kontrakt HTTP
└── BookingApplicationTests.java              start kontekstu Springa
```

Warstwy: controller odpowiada za HTTP i mapowanie na DTO, service za reguły biznesowe, repository za dostęp do danych. Encja nie jest zwracana z API.

## Testy

| Klasa | Zakres | Liczba testów |
|---|---|---|
| `BookingTest` | konstruktor, anulowanie | 3 |
| `BookingRepositoryTest` | zapytanie o konflikt (nakładanie, styk, inna sala, anulowana rezerwacja) | 5 |
| `BookingServiceTest` | reguły biznesowe i przypadki brzegowe | 15 |
| `BookingControllerTest` | kody HTTP, walidacja, format błędów, filtr listy | 15 |
| `BookingApplicationTests` | start kontekstu | 1 |
| **Razem** | | **39** |

Testy uruchamiane są komendą `./mvnw test` i przechodzą na Javie 17.

## Ograniczenia

- Dane są w pamięci. Po restarcie aplikacji rezerwacje znikają.
- Brak uwierzytelniania, zgodnie z zadaniem.
- Przy równoległych żądaniach dla tej samej sali i terminu może wystąpić wyścig. Opis i propozycje rozwiązań są w `NOTATKA.md`.
- Nie ma walidacji dat z przeszłości ani limitu długości rezerwacji, bo nie były wymagane.
- Filtr po nazwie sali jest dokładny (wielkość liter ma znaczenie).

## Użycie generatywnej AI

Przy implementacji korzystałem z narzędzia AI (Claude, Anthropic), zgodnie z zasadami zadania. Kod powstawał etapami, według wymagań z opisu zadania i moich decyzji projektowych: podziału na warstwy, reguł biznesowych, modelu danych i formatu błędów. Każdy etap sprawdzałem: uruchamiałem testy na Javie 17, weryfikowałem endpointy żądaniami HTTP i poprawiałem miejsca, w których wynik nie odpowiadał wymaganiom (np. komunikaty walidacji, obsługę błędów). Historia commitów pokazuje kolejne etapy pracy. Decyzje projektowe i kompromisy opisano w `NOTATKA.md`.

Treść README i NOTATKI szkicowano z pomocą AI na podstawie historii prac. Przejrzałem je, poprawiłem i uzupełniłem o własne wnioski.
