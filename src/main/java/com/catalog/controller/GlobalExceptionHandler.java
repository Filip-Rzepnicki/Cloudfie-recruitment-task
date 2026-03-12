package com.catalog.controller;

// importy potrzebne do obslugi wyjatkow
import com.catalog.service.ResourceNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Globalny handler wyjatkow - przechwytuje bledy z calej aplikacji i zamienia je na
 * ladne odpowiedzi JSON dla uzytkownika.
 *
 * Bez tego handlera, gdy cos poszloby nie tak, uzytkownik dostalby brzydki blad
 * z calym stacktrace-em. Dzieki temu wyglada to schludnie i profesjonalnie.
 *
 * @RestControllerAdvice - mowi Springowi ze ta klasa obsluguje wyjatki
 *   ze WSZYSTKICH kontrolerow w aplikacji (globalna obsluga bledow)
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Obsluga bledu 404 - zasob nie znaleziony.
     * Ten handler jest wywolywany kiedy rzucamy ResourceNotFoundException
     * (np. gdy ktos szuka producenta ktory nie istnieje).
     *
     * Zwracamy JSON z informacjami o bledzie:
     * {
     *   "timestamp": "2026-01-01T12:00:00",
     *   "status": 404,
     *   "error": "Not Found",
     *   "message": "Producer not found with id: 999"
     * }
     */
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleNotFound(ResourceNotFoundException ex) {
        // tworzymy mape z danymi bledu (LinkedHashMap zachowuje kolejnosc kluczy)
        Map<String, Object> daneOBledzie = new LinkedHashMap<>();

        // dodajemy informacje o bledzie krok po kroku
        LocalDateTime teraz = LocalDateTime.now();
        daneOBledzie.put("timestamp", teraz);                       // kiedy wystapil blad

        int kodBledu = HttpStatus.NOT_FOUND.value();
        daneOBledzie.put("status", kodBledu);                       // kod HTTP 404

        daneOBledzie.put("error", "Not Found");                     // typ bledu

        String komunikatBledu = ex.getMessage();
        daneOBledzie.put("message", komunikatBledu);                // szczegolowy komunikat

        // tworzymy odpowiedz HTTP z kodem 404
        ResponseEntity<Map<String, Object>> odpowiedz = ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(daneOBledzie);

        return odpowiedz;
    }

    /**
     * Obsluga bledu walidacji - nieprawidlowe dane wejsciowe.
     * Ten handler jest wywolywany kiedy uzytkownik wysle nieprawidlowe dane
     * (np. puste pole ktore jest wymagane).
     *
     * Zwracamy JSON z lista pol ktore nie przeszly walidacji:
     * {
     *   "timestamp": "2026-01-01T12:00:00",
     *   "status": 400,
     *   "error": "Validation Failed",
     *   "errors": {
     *     "name": "Product name is required"
     *   }
     * }
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidation(MethodArgumentNotValidException ex) {
        // tworzymy mape z danymi bledu
        Map<String, Object> daneOBledzie = new LinkedHashMap<>();

        LocalDateTime teraz = LocalDateTime.now();
        daneOBledzie.put("timestamp", teraz);

        int kodBledu = HttpStatus.BAD_REQUEST.value();
        daneOBledzie.put("status", kodBledu);                       // kod HTTP 400

        daneOBledzie.put("error", "Validation Failed");

        // zbieramy wszystkie bledy walidacji do osobnej mapy
        Map<String, String> listaWalidacji = new LinkedHashMap<>();

        // pobieramy liste bledow z wyjatku
        List<FieldError> bladyPol = ex.getBindingResult().getFieldErrors();

        // petla po kazdym bledzie walidacji
        for (int i = 0; i < bladyPol.size(); i++) {
            FieldError bladPola = bladyPol.get(i);

            // pobieramy nazwe pola (np. "name") i komunikat bledu (np. "Product name is required")
            String nazwaPola = bladPola.getField();
            String komunikat = bladPola.getDefaultMessage();

            listaWalidacji.put(nazwaPola, komunikat);
        }

        daneOBledzie.put("errors", listaWalidacji);

        // tworzymy odpowiedz z kodem 400 (Bad Request)
        ResponseEntity<Map<String, Object>> odpowiedz = ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(daneOBledzie);

        return odpowiedz;
    }

    /**
     * Obsluga wszystkich innych (nieoczekiwanych) bledow.
     * To jest "ostatnia deska ratunku" - jesli zaden inny handler nie przechwyci bledu,
     * ten go zlapie. Nie pokazujemy uzytkownikowi szczegolowego bledu (bezpieczenstwo!).
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGeneral(Exception ex) {
        // tworzymy mape z danymi bledu
        Map<String, Object> daneOBledzie = new LinkedHashMap<>();

        LocalDateTime teraz = LocalDateTime.now();
        daneOBledzie.put("timestamp", teraz);

        int kodBledu = HttpStatus.INTERNAL_SERVER_ERROR.value();
        daneOBledzie.put("status", kodBledu);                       // kod HTTP 500

        daneOBledzie.put("error", "Internal Server Error");

        // celowo nie pokazujemy szczegolowego bledu uzytkownikowi (bezpieczenstwo)
        daneOBledzie.put("message", "An unexpected error occurred");

        // tworzymy odpowiedz z kodem 500
        ResponseEntity<Map<String, Object>> odpowiedz = ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(daneOBledzie);

        return odpowiedz;
    }
}
