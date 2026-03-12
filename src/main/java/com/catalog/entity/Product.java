package com.catalog.entity;

// importy potrzebne do obslugi bazy danych i dat
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Klasa encji Product - reprezentuje produkt w naszej bazie danych.
 * Kazdy produkt ma nazwe, producenta i liste atrybutow (np. kolor, cena, waga).
 * Produkt jest powiazany z jednym producentem (relacja wiele-do-jednego).
 * Produkt moze miec wiele atrybutow (relacja jeden-do-wielu).
 *
 * @Entity - mowi JPA ze ta klasa odpowiada tabeli w bazie danych
 * @Table(name = "products") - nazwa tabeli w bazie
 */
@Entity
@Table(name = "products")
public class Product {

    /**
     * Unikalny identyfikator produktu - klucz glowny tabeli.
     * Baza danych sama generuje kolejne numery (auto-increment).
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Nazwa produktu - nie moze byc pusta (nullable = false).
     */
    @Column(nullable = false)
    private String name;

    /**
     * Producent tego produktu - relacja wiele-do-jednego.
     * Wiele produktow moze nalezec do jednego producenta.
     * FetchType.LAZY oznacza ze dane producenta sa ladowane "leniwie" -
     * czyli dopiero kiedy naprawde ich potrzebujemy (oszczedza pamiec).
     * @JoinColumn - wskazuje kolumne w tabeli products ktora laczy z tabela producers
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "producer_id", nullable = false)
    private Producer producer;

    /**
     * Lista atrybutow produktu (np. kolor, cena, waga, opis itd.)
     * CascadeType.ALL - operacje na produkcie automatycznie dotycza tez atrybutow
     *   (np. jak zapiszemy produkt to zapiszą sie tez jego atrybuty)
     * orphanRemoval = true - jesli usunemy atrybut z listy to zostanie tez usuniety z bazy
     */
    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ProductAttribute> attributes = new ArrayList<>();

    /**
     * Data i czas utworzenia produktu.
     * updatable = false - nie mozna zmienic daty utworzenia
     */
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * Data i czas ostatniej aktualizacji produktu.
     */
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    /**
     * Metoda wywolywana automatycznie przed PIERWSZYM zapisem do bazy.
     * Ustawiamy daty na aktualny czas.
     */
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    /**
     * Metoda wywolywana automatycznie przed KAZDA aktualizacja.
     * Aktualizujemy date modyfikacji na aktualny czas.
     */
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // --- Gettery i settery ---
    // Kazde pole prywatne potrzebuje gettera (do odczytu) i settera (do zapisu)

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

    public Producer getProducer() {
        return producer;
    }

    public void setProducer(Producer producer) {
        this.producer = producer;
    }

    public List<ProductAttribute> getAttributes() {
        return attributes;
    }

    public void setAttributes(List<ProductAttribute> attributes) {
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
