package com.catalog.service;

// importy klas DTO, encji i repozytorium
import com.catalog.dto.ProducerRequest;
import com.catalog.dto.ProducerResponse;
import com.catalog.entity.Producer;
import com.catalog.repository.ProducerRepository;
// importy Spring Framework
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Serwis (warstwa logiki biznesowej) dla producentow.
 * Serwis to posrednik miedzy kontrolerem (HTTP) a repozytorium (baza danych).
 * Tutaj piszemy cala logike naszej aplikacji - tworzenie, odczyt, aktualizacja, usuwanie.
 *
 * @Service - mowi Springowi ze ta klasa jest serwisem (Spring sam ja utworzy i wstrzyknie gdzie potrzeba)
 */
@Service
public class ProducerService {

    // repozytorium do komunikacji z baza danych - wstrzykujemy przez konstruktor
    private final ProducerRepository producerRepository;

    /**
     * Konstruktor - Spring automatycznie wstrzyknie tutaj repozytorium.
     * To sie nazywa "Constructor Injection" - najlepsza praktyka w Springu.
     */
    public ProducerService(ProducerRepository producerRepository) {
        this.producerRepository = producerRepository;
    }

    /**
     * Pobierz liste wszystkich producentow z bazy danych.
     * @Transactional(readOnly = true) - oznacza ze ta metoda tylko czyta dane
     * (nie zmienia nic w bazie), co pozwala na optymalizacje wydajnosci.
     */
    @Transactional(readOnly = true)
    public List<ProducerResponse> getAllProducers() {
        // pobieramy wszystkich producentow z bazy danych
        List<Producer> wszyscyProducenci = producerRepository.findAll();

        // tworzymy pusta liste na wyniki (odpowiedzi DTO)
        List<ProducerResponse> listaWynikow = new ArrayList<>();

        // petla po kazdym producencie z bazy
        for (int i = 0; i < wszyscyProducenci.size(); i++) {
            // bierzemy producenta z listy
            Producer producent = wszyscyProducenci.get(i);
            // zamieniamy go na DTO odpowiedzi
            ProducerResponse odpowiedz = zamienNaOdpowiedz(producent);
            // dodajemy do listy wynikow
            listaWynikow.add(odpowiedz);
        }

        // zwracamy gotowa liste
        return listaWynikow;
    }

    /**
     * Pobierz jednego producenta po jego ID.
     * Jesli producent nie istnieje - rzucamy wyjatek ResourceNotFoundException (blad 404).
     */
    @Transactional(readOnly = true)
    public ProducerResponse getProducerById(Long id) {
        // szukamy producenta w bazie po ID
        // Optional moze zawierac producenta albo byc pusty (jesli nie znaleziono)
        Optional<Producer> wynikSzukania = producerRepository.findById(id);

        // sprawdzamy czy producent zostal znaleziony
        if (wynikSzukania.isPresent()) {
            // jesli tak - pobieramy go z Optional i zamieniamy na DTO
            Producer znalezionyProducent = wynikSzukania.get();
            ProducerResponse odpowiedz = zamienNaOdpowiedz(znalezionyProducent);
            return odpowiedz;
        } else {
            // jesli nie znaleziono - rzucamy wyjatek (blad 404)
            throw new ResourceNotFoundException("Producer not found with id: " + id);
        }
    }

    /**
     * Utworz nowego producenta w bazie danych.
     * @Transactional - oznacza ze ta operacja jest w transakcji
     * (jesli cos pojdzie nie tak, zmiany zostana cofniete).
     */
    @Transactional
    public ProducerResponse createProducer(ProducerRequest request) {
        // tworzymy nowy obiekt encji Producer
        Producer nowyProducent = new Producer();

        // pobieramy nazwe z zadania uzytkownika
        String nazwaProducenta = request.getName();

        // ustawiamy nazwe w nowym obiekcie
        nowyProducent.setName(nazwaProducenta);

        // zapisujemy do bazy danych - repozytorium zwraca zapisany obiekt z wygenerowanym ID
        Producer zapisanyProducent = producerRepository.save(nowyProducent);

        // zamieniamy zapisana encje na DTO odpowiedzi
        ProducerResponse odpowiedz = zamienNaOdpowiedz(zapisanyProducent);

        // zwracamy odpowiedz
        return odpowiedz;
    }

    /**
     * Zaktualizuj istniejacego producenta.
     * Najpierw szukamy producenta po ID, potem zmieniamy jego dane.
     */
    @Transactional
    public ProducerResponse updateProducer(Long id, ProducerRequest request) {
        // szukamy producenta w bazie po ID
        Optional<Producer> wynikSzukania = producerRepository.findById(id);

        // sprawdzamy czy istnieje
        if (!wynikSzukania.isPresent()) {
            // jesli nie istnieje - rzucamy blad 404
            throw new ResourceNotFoundException("Producer not found with id: " + id);
        }

        // pobieramy znalezionego producenta
        Producer producent = wynikSzukania.get();

        // pobieramy nowa nazwe z zadania
        String nowaNazwa = request.getName();

        // zmieniamy nazwe na nowa
        producent.setName(nowaNazwa);

        // zapisujemy zaktualizowanego producenta do bazy
        Producer zapisanyProducent = producerRepository.save(producent);

        // zamieniamy na DTO i zwracamy
        ProducerResponse odpowiedz = zamienNaOdpowiedz(zapisanyProducent);
        return odpowiedz;
    }

    /**
     * Usun producenta z bazy danych.
     * Najpierw sprawdzamy czy producent istnieje - jesli nie, rzucamy blad 404.
     */
    @Transactional
    public void deleteProducer(Long id) {
        // sprawdzamy czy producent o podanym ID istnieje w bazie
        boolean czyIstnieje = producerRepository.existsById(id);

        if (!czyIstnieje) {
            // jesli nie istnieje - rzucamy blad
            throw new ResourceNotFoundException("Producer not found with id: " + id);
        }

        // usuwamy producenta z bazy
        producerRepository.deleteById(id);
    }

    /**
     * Metoda pomocnicza - zamienia encje Producer na obiekt ProducerResponse (DTO).
     * Kopiujemy wszystkie potrzebne pola z encji do DTO.
     * Robimy to zeby nie wystawiac encji bezposrednio na zewnatrz (to dobra praktyka).
     */
    private ProducerResponse zamienNaOdpowiedz(Producer producent) {
        // tworzymy nowy obiekt odpowiedzi
        ProducerResponse odpowiedz = new ProducerResponse();

        // kopiujemy pola z encji do DTO - jedno po drugim
        odpowiedz.setId(producent.getId());
        odpowiedz.setName(producent.getName());
        odpowiedz.setCreatedAt(producent.getCreatedAt());
        odpowiedz.setUpdatedAt(producent.getUpdatedAt());

        // zwracamy gotowe DTO
        return odpowiedz;
    }
}
