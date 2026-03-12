package com.catalog.dto;

// importujemy adnotacje do walidacji danych wejsciowych
import jakarta.validation.constraints.NotBlank;

/**
 * Klasa DTO (Data Transfer Object) dla zadania tworzenia/aktualizacji producenta.
 * DTO to taki "posrednik" - odbiera dane z zadania HTTP i przekazuje je dalej.
 * Dzieki temu nie wystawiamy bezposrednio naszej encji na zewnatrz.
 * Uzytkownik wysyla JSON z polem "name", a Spring automatycznie mapuje to na te klase.
 */
public class ProducerRequest {

    /**
     * Nazwa producenta ktora chcemy ustawic.
     * @NotBlank - walidacja: pole nie moze byc puste ani skladac sie z samych spacji.
     * Jesli ktos wysle puste pole, dostanie blad z komunikatem "Producer name is required".
     */
    @NotBlank(message = "Producer name is required")
    private String name;

    // getter - zwraca nazwe producenta
    public String getName() {
        return name;
    }

    // setter - ustawia nazwe producenta (Spring uzywa tego przy deserializacji JSON)
    public void setName(String name) {
        this.name = name;
    }
}
