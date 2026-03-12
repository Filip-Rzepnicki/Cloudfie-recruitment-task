package com.catalog.dto;

// import klasy do obslugi dat i czasu
import java.time.LocalDateTime;

/**
 * Klasa DTO dla odpowiedzi z danymi producenta.
 * Kiedy uzytkownik pyta o producenta, zwracamy mu te dane w formacie JSON.
 * To jest to co uzytkownik "widzi" - nie pokazujemy mu calej encji z bazy danych,
 * tylko wybrane pola ktore sa mu potrzebne.
 */
public class ProducerResponse {

    // unikalny identyfikator producenta
    private Long id;

    // nazwa producenta
    private String name;

    // kiedy producent zostal dodany do bazy
    private LocalDateTime createdAt;

    // kiedy producent byl ostatnio zaktualizowany
    private LocalDateTime updatedAt;

    // --- Gettery i settery ---
    // Spring uzywa ich do automatycznego tworzenia JSON-a z tego obiektu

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
