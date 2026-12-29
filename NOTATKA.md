# Notatka projektowa

## Decyzje projektowe

- **Warstwy.** Controller mapuje HTTP na DTO, service zawiera reguły biznesowe, repository odpowiada za dane. Encja `Booking` nie jest zwracana z API; odpowiedzi to rekordy `BookingResponse`.
- **Walidacja w dwóch miejscach.** Bean Validation (`@NotBlank`, `@NotNull`, `@Size`) sprawdza format wejścia i zwraca 400 z listą pól. Reguła „koniec po początku” i konflikt terminów są w service, bo zależą od logiki domenowej i stanu bazy.
- **Konflikt liczony zapytaniem, nie w pamięci.** Metoda `existsBy…LessThanAndEndTimeGreaterThan` sprawdza nakładanie po stronie bazy. Warunek `start < newEnd AND end > newStart` obsługuje wszystkie układy przedziałów. Styk (koniec jednej rezerwacji = początek drugiej) nie jest konfliktem.
- **Kolejność argumentów.** Oba parametry zapytania mają typ `LocalDateTime`, więc kompilator nie wykryje ich zamiany. Dlatego Javadoc opisuje kolejność, a testy serwisu sprawdzają przypadki graniczne.
- **Anulowanie przez zmianę statusu**, nie usuwanie. Historia zostaje, a termin wraca do puli, bo konflikt liczy tylko rezerwacje `ACTIVE`.
- **Idempotentne anulowanie.** Drugie wywołanie `cancel` zwraca 200 ze statusem `CANCELLED`, zamiast błędu.
- **Błędy w formacie RFC 7807 (`ProblemDetail`)** dla wszystkich przypadków: wyjątki domenowe, walidacja, błędy Springa (404, 405, 415) i nieoczekiwane wyjątki (500). Odpowiedź 500 nie zawiera szczegółów technicznych, a pełny wyjątek trafia do logu.
- **Język komunikatów: polski**, spójny w walidacji, wyjątkach i tytułach błędów.
- **`spring.jpa.open-in-view=false`.** Mapowanie na DTO odbywa się w kontrolerze, więc leniwe ładowanie nie jest potrzebne, a wyłączenie OSIV zapobiega zapytaniom w trakcie tworzenia odpowiedzi.
- **H2 w pamięci** na potrzeby zadania. Przejście na PostgreSQL wymaga zmiany konfiguracji datasource i zależności.
- **Spring Boot 4.2.1**, najnowsza stabilna wersja. Przy testach MockMvc trzeba było sprawdzić nazwy pakietów w tej wersji.

## Co było najtrudniejsze

Najtrudniejsze było sprawdzenie, czy API zachowuje się spójnie. Testy jednostkowe przechodziły, ale ręczne żądania pokazały, że błędy generowane przez Springa (np. nieistniejący adres, zła metoda HTTP, zły Content-Type) mają inny format niż reszta. Dopisałem ich obsługę w `GlobalExceptionHandler` i testy, które to pilnują. Drugą trudnością było środowisko: domyślną wersją Javy na moim komputerze była 25, a zadanie wskazuje 17. Dopiero po instalacji JDK 17 uruchomiłem testy na właściwej wersji.

## Znane ograniczenia

- **Wyścig przy równoległych żądaniach.** Sprawdzenie konfliktu i zapis to dwa kroki. Dwa żądania dla tej samej sali i terminu, wysłane równocześnie, mogą oba przejść sprawdzenie przed zapisem. W H2 i PostgreSQL przy domyślnej izolacji to realny problem, choć w tym zadaniu mało prawdopodobny.
- **Brak walidacji dat z przeszłości** i limitu daty. Nie były wymagane, więc API przyjmuje np. rok 999999998.
- **Wartości `null`** są blokowane przez walidację w kontrolerze. Serwis nie sprawdza ich sam.
- **Filtr po nazwie sali jest dokładny** (wielkość liter ma znaczenie).
- **Brak paginacji** listy rezerwacji.
- **Dane w pamięci.** Restart aplikacji kasuje rezerwacje.

## Co poprawiłbym przy większej ilości czasu
Te punkty uważam za najważniejsze do zrobienia, w kolejności:

1. **Zabezpieczenie przed wyścigiem:** encja `Room` z blokadą `PESSIMISTIC_WRITE` albo ograniczenie `EXCLUDE USING gist` w PostgreSQL. Dopiero testy współbieżności, które wymuszają wyścig, pokażą, że rozwiązanie działa.
2. **Walidacja dat:** brak rezerwacji w przeszłości i limit długości. Test ręczny pokazał, że API ich dziś nie blokuje.
3. **Encja `Room`** zamiast wolnego tekstu `roomName`. Dziś literówka w nazwie tworzy nową „salę”.
4. **Dokumentacja OpenAPI** (Swagger), żeby API dało się przeglądać i testować z przeglądarki.
5. **Migracje schematu** (Flyway) zamiast `ddl-auto=create-drop`.
6. **Paginacja i sortowanie** listy rezerwacji.

## Wnioski

Wniosek z tej pracy: wygenerowany kod przechodził testy, ale nie zawsze spełniał wymagania. Dlatego sprawdzałem każdy etap ręcznie, a nie tylko wynik `mvn test`.
