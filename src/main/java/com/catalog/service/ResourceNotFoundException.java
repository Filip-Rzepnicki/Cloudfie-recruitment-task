package com.catalog.service;

// importy do obslugi kodow HTTP
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Wlasny wyjatek (exception) ktory rzucamy kiedy nie mozemy znalezc zasobu w bazie danych.
 * Na przyklad kiedy ktos pyta o producenta o ID=999 a taki nie istnieje.
 *
 * @ResponseStatus(HttpStatus.NOT_FOUND) - mowi Springowi ze kiedy ten wyjatek zostanie rzucony,
 * to serwer powinien zwrocic kod HTTP 404 (Not Found - nie znaleziono).
 *
 * Rozszerzamy RuntimeException - dzieki temu nie musimy uzywac try-catch wszedzie
 * (to jest tak zwany "unchecked exception").
 */
@ResponseStatus(HttpStatus.NOT_FOUND)
public class ResourceNotFoundException extends RuntimeException {

    /**
     * Konstruktor - tworzymy wyjatek z wiadomoscia opisujaca co nie zostalo znalezione.
     * Na przyklad: "Producer not found with id: 999"
     */
    public ResourceNotFoundException(String message) {
        // super() wywoluje konstruktor klasy nadrzednej (RuntimeException)
        // i przekazuje mu nasz komunikat bledu
        super(message);
    }
}
