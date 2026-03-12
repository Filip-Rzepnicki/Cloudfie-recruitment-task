package com.catalog.controller;

// importy klas DTO i serwisu
import com.catalog.dto.ProducerRequest;
import com.catalog.dto.ProducerResponse;
import com.catalog.service.ProducerService;
// import do walidacji danych wejsciowych
import jakarta.validation.Valid;
// importy Spring dla HTTP
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Kontroler REST API dla producentow.
 * Kontroler to klasa ktora odbiera zadania HTTP od uzytkownika (przegladarki, Postmana itp.)
 * i deleguje je do serwisu. Kontroler NIE zawiera logiki biznesowej - tylko przyjmuje
 * i zwraca dane.
 *
 * @RestController - mowi Springowi ze ta klasa obsluguje zadania REST
 *   (automatycznie zamienia obiekty Java na JSON)
 * @RequestMapping("/api/producers") - wszystkie endpointy w tym kontrolerze
 *   zaczynaja sie od /api/producers
 */
@RestController
@RequestMapping("/api/producers")
public class ProducerController {

    // serwis z logika biznesowa - wstrzykujemy przez konstruktor
    private final ProducerService producerService;

    /**
     * Konstruktor - Spring automatycznie wstrzykuje serwis.
     */
    public ProducerController(ProducerService producerService) {
        this.producerService = producerService;
    }

    /**
     * Endpoint GET /api/producers - pobierz liste wszystkich producentow.
     * Zwraca liste producentow w formacie JSON z kodem HTTP 200 (OK).
     */
    @GetMapping
    public ResponseEntity<List<ProducerResponse>> getAllProducers() {
        // pobieramy liste wszystkich producentow z serwisu
        List<ProducerResponse> listaProducentow = producerService.getAllProducers();

        // tworzymy odpowiedz HTTP z kodem 200 (OK) i lista w ciele odpowiedzi
        ResponseEntity<List<ProducerResponse>> odpowiedz = ResponseEntity.ok(listaProducentow);

        return odpowiedz;
    }

    /**
     * Endpoint GET /api/producers/{id} - pobierz jednego producenta po ID.
     * @PathVariable - pobiera wartosc {id} z adresu URL.
     * Na przyklad: GET /api/producers/1 -> id = 1
     */
    @GetMapping("/{id}")
    public ResponseEntity<ProducerResponse> getProducerById(@PathVariable Long id) {
        // szukamy producenta po ID w serwisie
        ProducerResponse znalezionyProducent = producerService.getProducerById(id);

        // zwracamy producenta z kodem 200 (OK)
        ResponseEntity<ProducerResponse> odpowiedz = ResponseEntity.ok(znalezionyProducent);

        return odpowiedz;
    }

    /**
     * Endpoint POST /api/producers - utworz nowego producenta.
     * @Valid - wlacza walidacje danych wejsciowych (sprawdza @NotBlank itp.)
     * @RequestBody - Spring automatycznie zamienia JSON z body zadania na obiekt ProducerRequest
     * Zwraca kod HTTP 201 (Created) i dane nowego producenta.
     */
    @PostMapping
    public ResponseEntity<ProducerResponse> createProducer(@Valid @RequestBody ProducerRequest request) {
        // tworzymy nowego producenta przez serwis
        ProducerResponse utworzonyProducent = producerService.createProducer(request);

        // budujemy odpowiedz HTTP z kodem 201 (Created)
        ResponseEntity<ProducerResponse> odpowiedz = ResponseEntity
                .status(HttpStatus.CREATED)
                .body(utworzonyProducent);

        return odpowiedz;
    }

    /**
     * Endpoint PUT /api/producers/{id} - zaktualizuj producenta.
     * PUT oznacza pelna aktualizacje zasobu.
     */
    @PutMapping("/{id}")
    public ResponseEntity<ProducerResponse> updateProducer(
            @PathVariable Long id,
            @Valid @RequestBody ProducerRequest request) {
        // aktualizujemy producenta w serwisie
        ProducerResponse zaktualizowanyProducent = producerService.updateProducer(id, request);

        // zwracamy zaktualizowanego producenta z kodem 200 (OK)
        ResponseEntity<ProducerResponse> odpowiedz = ResponseEntity.ok(zaktualizowanyProducent);

        return odpowiedz;
    }

    /**
     * Endpoint DELETE /api/producers/{id} - usun producenta.
     * Zwraca kod HTTP 204 (No Content) - oznacza sukces bez zawartosci w odpowiedzi.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProducer(@PathVariable Long id) {
        // usuwamy producenta przez serwis
        producerService.deleteProducer(id);

        // budujemy pusta odpowiedz z kodem 204 (No Content)
        ResponseEntity<Void> odpowiedz = ResponseEntity.noContent().build();

        return odpowiedz;
    }
}
