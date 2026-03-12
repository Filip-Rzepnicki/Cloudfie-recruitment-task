package com.catalog;

// importujemy klasy potrzebne do uruchomienia aplikacji Spring Boot
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Glowna klasa naszej aplikacji - to od niej wszystko sie zaczyna.
 * Adnotacja @SpringBootApplication mowi Springowi ze to jest nasza glowna klasa
 * i zeby automatycznie skanowal wszystkie inne klasy w tym pakiecie i podpakietach.
 * Dzieki temu Spring sam znajdzie nasze kontrolery, serwisy, repozytoria itd.
 */
@SpringBootApplication
public class CatalogApplication {

    /**
     * Metoda main - punkt wejscia do programu (jak w kazdym programie Java).
     * SpringApplication.run() uruchamia caly serwer i nasz REST API.
     * Po uruchomieniu aplikacja bedzie dostepna pod adresem http://localhost:8080
     */
    public static void main(String[] args) {
        // ta linijka uruchamia cala aplikacje Spring Boot
        SpringApplication.run(CatalogApplication.class, args);
    }
}
