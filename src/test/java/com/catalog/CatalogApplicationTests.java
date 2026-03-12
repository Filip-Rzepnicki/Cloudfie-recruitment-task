package com.catalog;

// importy do testowania
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Test glownej klasy aplikacji.
 * Sprawdza czy cala aplikacja Spring Boot poprawnie sie uruchamia.
 *
 * @SpringBootTest - mowi Springowi zeby uruchomil cala aplikacje do testow
 *   (laduje wszystkie beany, kontekst, baze danych itd.)
 */
@SpringBootTest
class CatalogApplicationTests {

    /**
     * Test sprawdzajacy czy kontekst aplikacji sie laduje bez bledow.
     * Jesli cos jest zle skonfigurowane (np. blad w encji, brak beana itp.),
     * ten test nie przejdzie. To taki "smoke test" - najwazniejszy test w projekcie.
     */
    @Test
    void contextLoads() {
        // celowo pusta metoda - sam fakt ze aplikacja sie uruchomila oznacza sukces
    }
}
