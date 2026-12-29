# Notatka projektowa

## Decyzje projektowe

- **Warstwy:** controller mapuje HTTP na DTO, service zawiera reguły biznesowe, repository odpowiada za dane. Encja nie wychodzi z API.
- **Walidacja:** format wejścia sprawdza Bean Validation (400 z listą pól). Reguła „koniec po początku” i konflikt terminów są w service.
- **Konflikt w bazie:** zapytanie `existsBy…LessThanAndEndTimeGreaterThan` sprawdza `start < newEnd AND end > newStart` dla rezerwacji `ACTIVE`. Styk przedziałów nie jest konfliktem. Oba parametry mają typ `LocalDateTime`, więc ich kolejność opisano w Javadocu i sprawdzono testami.
- **Anulowanie** przez zmianę statusu, nie usuwanie. Drugie anulowanie zwraca 200.
- **Błędy w ProblemDetail (RFC 7807)** dla wszystkich przypadków, także 404, 405, 415 i 500. Odpowiedź 500 nie zdradza szczegółów, a wyjątek trafia do logu.
- **Język komunikatów:** polski.
- **`open-in-view=false`:** odpowiedzi budowane są z DTO w kontrolerze, więc leniwe ładowanie nie jest potrzebne.
- **H2 w pamięci** na potrzeby zadania.

## Co było najtrudniejsze

Testy jednostkowe przechodziły, ale ręczne żądania pokazały, że błędy Springa (nieistniejący adres, zła metoda, zły Content-Type) mają inny format niż reszta. Dopisałem ich obsługę i testy. Drugą trudnością było środowisko: domyślna Java na moim komputerze to 25, a zadanie wskazuje 17. Testy uruchomiłem dopiero na JDK 17.

## Znane ograniczenia

- **Wyścig:** sprawdzenie konfliktu i zapis to dwa kroki, więc równoległe żądania na ten sam termin mogą oba przejść.
- **Brak walidacji dat z przeszłości** i limitu długości, bo nie były wymagane.
- **Dane w pamięci**, brak paginacji, filtr po sali jest dokładny.

## Co poprawiłbym

1. Blokada przy zapisie (encja `Room` z `PESSIMISTIC_WRITE` albo ograniczenie `EXCLUDE` w PostgreSQL) i testy współbieżności.
2. Walidacja dat: brak rezerwacji w przeszłości, limit długości.
3. Encja `Room` zamiast tekstu `roomName`.
4. Flyway zamiast `ddl-auto=create-drop`, paginacja listy, dokumentacja OpenAPI.

## Wnioski

Wygenerowany kod przechodził testy, ale nie zawsze spełniał wymagania. Dlatego sprawdzałem każdy etap ręcznie, a nie tylko wynik `mvn test`.
