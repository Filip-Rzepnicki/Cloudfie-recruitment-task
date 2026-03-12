package com.catalog.dto;

// importy do walidacji danych wejsciowych
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
// Map to kolekcja par klucz-wartosc (uzywamy do atrybutow produktu)
import java.util.Map;

/**
 * Klasa DTO dla zadania tworzenia/aktualizacji produktu.
 * Uzytkownik wysyla JSON z nazwa produktu, ID producenta i opcjonalnie atrybutami.
 * Przyklad JSON-a ktory uzytkownik wysyla:
 * {
 *   "name": "Galaxy S24",
 *   "producerId": 1,
 *   "attributes": {
 *     "kolor": "szary",
 *     "cena": "899.99"
 *   }
 * }
 */
public class ProductRequest {

    /**
     * Nazwa produktu - pole wymagane.
     * @NotBlank sprawdza ze nazwa nie jest pusta ani null.
     */
    @NotBlank(message = "Product name is required")
    private String name;

    /**
     * ID producenta do ktorego przypisujemy produkt - pole wymagane.
     * @NotNull sprawdza ze ID nie jest null (musi byc podane).
     */
    @NotNull(message = "Producer ID is required")
    private Long producerId;

    /**
     * Mapa atrybutow produktu - pole opcjonalne.
     * Klucz to nazwa atrybutu (np. "kolor"), wartosc to jego wartosc (np. "czerwony").
     * Moze byc null jesli produkt nie ma zadnych dodatkowych atrybutow.
     */
    private Map<String, String> attributes;

    // getter i setter dla nazwy produktu
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    // getter i setter dla ID producenta
    public Long getProducerId() {
        return producerId;
    }

    public void setProducerId(Long producerId) {
        this.producerId = producerId;
    }

    // getter i setter dla atrybutow
    public Map<String, String> getAttributes() {
        return attributes;
    }

    public void setAttributes(Map<String, String> attributes) {
        this.attributes = attributes;
    }
}
