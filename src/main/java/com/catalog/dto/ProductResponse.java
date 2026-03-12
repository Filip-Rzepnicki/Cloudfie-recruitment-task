package com.catalog.dto;

// importy do obslugi dat i mapy atrybutow
import java.time.LocalDateTime;
import java.util.Map;

/**
 * Klasa DTO dla odpowiedzi z danymi produktu.
 * To jest to co uzytkownik dostaje w odpowiedzi kiedy pyta o produkt.
 * Zawiera wszystkie wazne informacje: nazwe, producenta, atrybuty i daty.
 * Przyklad odpowiedzi JSON:
 * {
 *   "id": 1,
 *   "name": "Galaxy S24",
 *   "producer": { "id": 1, "name": "Samsung" },
 *   "attributes": { "kolor": "szary", "cena": "899.99" },
 *   "createdAt": "2026-01-01T12:00:00",
 *   "updatedAt": "2026-01-01T12:00:00"
 * }
 */
public class ProductResponse {

    // unikalny identyfikator produktu
    private Long id;

    // nazwa produktu
    private String name;

    // dane producenta - zagniezdzone jako osobny obiekt w JSON-ie
    private ProducerResponse producer;

    // mapa atrybutow produktu (klucz -> wartosc)
    private Map<String, String> attributes;

    // data utworzenia produktu
    private LocalDateTime createdAt;

    // data ostatniej aktualizacji
    private LocalDateTime updatedAt;

    // --- Gettery i settery ---

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public ProducerResponse getProducer() {
        return producer;
    }

    public void setProducer(ProducerResponse producer) {
        this.producer = producer;
    }

    public Map<String, String> getAttributes() {
        return attributes;
    }

    public void setAttributes(Map<String, String> attributes) {
        this.attributes = attributes;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
