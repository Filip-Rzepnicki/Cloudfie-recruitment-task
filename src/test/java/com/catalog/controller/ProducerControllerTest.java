package com.catalog.controller;

// importy potrzebne do testow
import com.catalog.dto.ProducerRequest;
// ObjectMapper sluzy do zamiany obiektow Java na JSON i odwrotnie
import com.fasterxml.jackson.databind.ObjectMapper;
// importy JUnit 5 (framework do testow)
import org.junit.jupiter.api.Test;
// importy Spring do testow
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
// MockMvc pozwala symulowac zadania HTTP bez uruchamiania prawdziwego serwera
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

// importy statyczne do asercji i budowania zadan HTTP
import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Testy integracyjne kontrolera ProducerController.
 * Testujemy cala aplikacje - od zadania HTTP az do bazy danych.
 *
 * @SpringBootTest - uruchamia cala aplikacje do testow
 * @AutoConfigureMockMvc - automatycznie konfiguruje MockMvc
 *   (narzedzie do symulowania zadan HTTP w testach)
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ProducerControllerTest {

    // MockMvc - pozwala nam wysylac "udawane" zadania HTTP i sprawdzac odpowiedzi
    // @Autowired - Spring automatycznie wstrzykuje ten obiekt
    @Autowired
    private MockMvc mockMvc;

    // ObjectMapper - zamienia obiekty Java na JSON (potrzebny do wysylania danych w testach)
    @Autowired
    private ObjectMapper objectMapper;

    /**
     * Test: czy endpoint GET /api/producers zwraca liste producentow.
     * Sprawdzamy czy:
     * - odpowiedz ma kod 200 (OK)
     * - lista ma co najmniej 3 elementy (tyle dodalismy w danych testowych)
     */
    @Test
    void shouldListAllProducers() throws Exception {
        // definiujemy adres URL endpointu
        String adresEndpointu = "/api/producers";

        // wysylamy zadanie GET na /api/producers i sprawdzamy odpowiedz
        mockMvc.perform(get(adresEndpointu))
                // sprawdzamy czy status odpowiedzi to 200 (OK)
                .andExpect(status().isOk())
                // sprawdzamy czy lista ma co najmniej 3 elementy
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(3))));
    }

    /**
     * Test: czy mozna pobrac producenta po ID.
     * Sprawdzamy czy producent o ID=1 ma nazwe "Samsung".
     */
    @Test
    void shouldGetProducerById() throws Exception {
        // definiujemy adres URL z ID producenta
        String adresEndpointu = "/api/producers/1";

        // oczekiwana nazwa producenta o ID=1
        String oczekiwanaNazwa = "Samsung";

        // wysylamy GET i sprawdzamy odpowiedz
        mockMvc.perform(get(adresEndpointu))
                // sprawdzamy czy status to 200
                .andExpect(status().isOk())
                // sprawdzamy czy nazwa producenta sie zgadza
                .andExpect(jsonPath("$.name").value(oczekiwanaNazwa));
    }

    /**
     * Test: czy mozna utworzyc nowego producenta.
     * Wysylamy POST z danymi nowego producenta i sprawdzamy odpowiedz.
     */
    @Test
    void shouldCreateProducer() throws Exception {
        // przygotowujemy dane nowego producenta
        ProducerRequest daneProducenta = new ProducerRequest();
        String nazwaNowego = "LG Electronics";
        daneProducenta.setName(nazwaNowego);

        // zamieniamy obiekt Java na tekst JSON
        String jsonDoWyslania = objectMapper.writeValueAsString(daneProducenta);

        // definiujemy adres endpointu
        String adresEndpointu = "/api/producers";

        // wysylamy POST z danymi w formacie JSON
        mockMvc.perform(post(adresEndpointu)
                        .contentType(MediaType.APPLICATION_JSON)   // ustawiamy typ zawartosci na JSON
                        .content(jsonDoWyslania))                   // dodajemy dane JSON
                // sprawdzamy czy status to 201 (Created)
                .andExpect(status().isCreated())
                // sprawdzamy czy zwrocona nazwa to "LG Electronics"
                .andExpect(jsonPath("$.name").value(nazwaNowego))
                // sprawdzamy czy zostalo nadane ID
                .andExpect(jsonPath("$.id").exists());
    }

    /**
     * Test: czy mozna zaktualizowac producenta.
     * Zmieniamy nazwe producenta o ID=3 na "Sony Corporation".
     */
    @Test
    void shouldUpdateProducer() throws Exception {
        // przygotowujemy nowe dane producenta
        ProducerRequest noweDane = new ProducerRequest();
        String nowaNazwa = "Sony Corporation";
        noweDane.setName(nowaNazwa);

        // zamieniamy na JSON
        String jsonDoWyslania = objectMapper.writeValueAsString(noweDane);

        // adres endpointu z ID producenta do aktualizacji
        String adresEndpointu = "/api/producers/3";

        // wysylamy PUT z nowymi danymi
        mockMvc.perform(put(adresEndpointu)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonDoWyslania))
                // sprawdzamy czy status to 200 (OK)
                .andExpect(status().isOk())
                // sprawdzamy czy nazwa zostala zmieniona
                .andExpect(jsonPath("$.name").value(nowaNazwa));
    }

    /**
     * Test: czy dostajemy blad 404 dla nieistniejacego producenta.
     * Probujemy pobrac producenta o ID=999 (nie istnieje w bazie).
     */
    @Test
    void shouldReturn404ForNonExistentProducer() throws Exception {
        // adres endpointu z ID ktore nie istnieje w bazie
        String adresEndpointu = "/api/producers/999";

        // probujemy pobrac producenta ktory nie istnieje
        mockMvc.perform(get(adresEndpointu))
                // powinien zwrocic status 404 (Not Found)
                .andExpect(status().isNotFound());
    }
}
