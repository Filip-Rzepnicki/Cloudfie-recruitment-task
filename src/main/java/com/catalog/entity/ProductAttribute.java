package com.catalog.entity;

// importy potrzebne do obslugi encji JPA
import jakarta.persistence.*;

/**
 * Klasa encji ProductAttribute - reprezentuje pojedynczy atrybut produktu.
 * Atrybuty to pary klucz-wartosc, np. "kolor" -> "czerwony", "cena" -> "99.99".
 * Dzieki temu kazdy produkt moze miec rozna liczbe atrybutow (od kilku do kilkuset).
 *
 * @Entity - mapowanie na tabele w bazie
 * @Table - ustawiamy nazwe tabeli i ograniczenie unikalnosci
 *   (ten sam produkt nie moze miec dwoch atrybutow o tej samej nazwie)
 */
@Entity
@Table(name = "product_attributes",
        uniqueConstraints = @UniqueConstraint(columnNames = {"product_id", "attribute_name"}))
public class ProductAttribute {

    /**
     * Unikalny identyfikator atrybutu - klucz glowny.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Produkt do ktorego nalezy ten atrybut - relacja wiele-do-jednego.
     * Wiele atrybutow moze nalezec do jednego produktu.
     * FetchType.LAZY - dane produktu ladowane sa dopiero gdy sa potrzebne.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    /**
     * Nazwa atrybutu, np. "kolor", "cena", "waga", "opis" itd.
     * Nie moze byc pusta.
     */
    @Column(name = "attribute_name", nullable = false)
    private String attributeName;

    /**
     * Wartosc atrybutu, np. "czerwony", "99.99", "500g".
     * Moze miec maksymalnie 4000 znakow (dla dlugich opisow).
     * Nie moze byc pusta.
     */
    @Column(name = "attribute_value", nullable = false, length = 4000)
    private String attributeValue;

    // --- Gettery i settery ---

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public String getAttributeName() {
        return attributeName;
    }

    public void setAttributeName(String attributeName) {
        this.attributeName = attributeName;
    }

    public String getAttributeValue() {
        return attributeValue;
    }

    public void setAttributeValue(String attributeValue) {
        this.attributeValue = attributeValue;
    }
}
