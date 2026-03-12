package com.catalog.entity;

// importy potrzebne do obslugi bazy danych (JPA) i dat
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Klasa encji Producer - reprezentuje producenta w bazie danych.
 * Kazdy producent ma swoje id, nazwe, date utworzenia i date aktualizacji.
 * Producent moze miec wiele produktow (relacja jeden-do-wielu).
 *
 * @Entity - mowi JPA ze ta klasa jest mapowana na tabele w bazie danych
 * @Table(name = "producers") - okreslamy nazwe tabeli w bazie danych
 */
@Entity
@Table(name = "producers")
public class Producer {

    /**
     * Unikalny identyfikator producenta w bazie danych.
     * @Id - oznacza ze to jest klucz glowny tabeli
     * @GeneratedValue - baza danych sama generuje kolejne numery (auto-increment)
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Nazwa producenta - musi byc unikalna i nie moze byc pusta.
     * @Column - pozwala nam ustawic dodatkowe ograniczenia na kolumne
     * nullable = false oznacza ze wartosc nie moze byc null
     * unique = true oznacza ze nie moze byc dwoch producentow o tej samej nazwie
     */
    @Column(nullable = false, unique = true)
    private String name;

    /**
     * Data i czas utworzenia producenta w bazie.
     * updatable = false oznacza ze tej kolumny nie mozna zmieniac po utworzeniu
     */
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * Data i czas ostatniej aktualizacji producenta.
     */
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    /**
     * Lista produktow nalezacych do tego producenta.
     * mappedBy = "producer" oznacza ze pole "producer" w klasie Product jest wlascicielem relacji
     * Uzywamy ArrayList jako domyslna implementacje listy
     */
    @OneToMany(mappedBy = "producer")
    private List<Product> products = new ArrayList<>();

    /**
     * Ta metoda jest automatycznie wywolywana PRZED zapisaniem nowego producenta do bazy.
     * Ustawiamy w niej daty utworzenia i aktualizacji na aktualny czas.
     */
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    /**
     * Ta metoda jest automatycznie wywolywana PRZED aktualizacja istniejacego producenta.
     * Aktualizujemy date modyfikacji na aktualny czas.
     */
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // --- Gettery i settery ---
    // Gettery sluza do odczytywania wartosci pol
    // Settery sluza do ustawiania wartosci pol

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

    public List<Product> getProducts() {
        return products;
    }

    public void setProducts(List<Product> products) {
        this.products = products;
    }
}
