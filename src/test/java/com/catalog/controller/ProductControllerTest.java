package com.catalog.controller;

// importy potrzebne do testow
import com.catalog.dto.ProductRequest;
// ObjectMapper zamienia obiekty Java na JSON i odwrotnie
import com.fasterxml.jackson.databind.ObjectMapper;
// importy JUnit 5 (framework do testow jednostkowych i integracyjnych)
import org.junit.jupiter.api.Test;
// importy Spring do testow
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
// MockMvc symuluje zadania HTTP w testach
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

// importy statyczne - pozwalaja uzywac metod bez nazwy klasy (np. get() zamiast MockMvcRequestBuilders.get())
import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Testy integracyjne kontrolera ProductController.
 * Testujemy pelny przeplyw - od zadania HTTP przez kontroler, serwis, repozytorium az do bazy.
 * Kazdy test sprawdza inny scenariusz uzycia API.
 *
 * @SpringBootTest - uruchamia cala aplikacje Spring Boot do testow
 * @AutoConfigureMockMvc - automatycznie tworzy MockMvc do symulowania zadan HTTP
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ProductControllerTest {

    // MockMvc - narzedzie do wysylania testowych zadan HTTP
    @Autowired
    private MockMvc mockMvc;

    // ObjectMapper - konwertuje obiekty Java <-> JSON
    @Autowired
    private ObjectMapper objectMapper;

    /**
     * Test: czy endpoint GET /api/products zwraca liste wszystkich produktow.
     * Sprawdzamy czy lista ma co najmniej 4 produkty (tyle dodalismy w danych testowych)
     * i czy kazdy produkt ma wymagane pola: name, producer, attributes.
     */
    @Test
    void shouldListAllProducts() throws Exception {
        // definiujemy adres endpointu
        String adresEndpointu = "/api/products";

        // wysylamy zadanie GET i sprawdzamy odpowiedz
        mockMvc.perform(get(adresEndpointu))
                .andExpect(status().isOk())              // sprawdzamy kod 200
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(4))))  // min 4 produkty
                .andExpect(jsonPath("$[0].name").exists())        // pierwszy produkt ma nazwe
                .andExpect(jsonPath("$[0].producer").exists())    // pierwszy produkt ma producenta
                .andExpect(jsonPath("$[0].attributes").exists()); // pierwszy produkt ma atrybuty
    }

    /**
     * Test: czy mozna pobrac produkt po ID.
     * Sprawdzamy czy produkt o ID=1 to "Galaxy S24" od Samsunga z kolorem "Titanium Gray".
     */
    @Test
    void shouldGetProductById() throws Exception {
        // definiujemy adres endpointu z ID produktu
        String adresEndpointu = "/api/products/1";

        // oczekiwane wartosci
        String oczekiwanaNazwa = "Galaxy S24";
        String oczekiwanyProducent = "Samsung";
        String oczekiwanyKolor = "Titanium Gray";

        // wysylamy GET i sprawdzamy odpowiedz
        mockMvc.perform(get(adresEndpointu))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))                          // ID = 1
                .andExpect(jsonPath("$.name").value(oczekiwanaNazwa))           // nazwa produktu
                .andExpect(jsonPath("$.producer.name").value(oczekiwanyProducent))  // nazwa producenta
                .andExpect(jsonPath("$.attributes.color").value(oczekiwanyKolor)); // kolor
    }

    /**
     * Test: czy dostajemy blad 404 dla nieistniejacego produktu.
     * Probujemy pobrac produkt o ID=999 (nie istnieje).
     */
    @Test
    void shouldReturn404ForNonExistentProduct() throws Exception {
        // adres z nieistniejacym ID
        String adresEndpointu = "/api/products/999";

        // oczekiwany komunikat bledu
        String oczekiwanyKomunikat = "Product not found with id: 999";

        mockMvc.perform(get(adresEndpointu))
                .andExpect(status().isNotFound())                                // kod 404
                .andExpect(jsonPath("$.message").value(oczekiwanyKomunikat));    // komunikat bledu
    }

    /**
     * Test: czy mozna utworzyc nowy produkt z atrybutami.
     * Tworzymy "Galaxy Watch 6" od Samsunga z 3 atrybutami.
     */
    @Test
    void shouldCreateProduct() throws Exception {
        // przygotowujemy dane nowego produktu
        ProductRequest daneNowegoProduktu = new ProductRequest();

        String nazwaProduktu = "Galaxy Watch 6";
        daneNowegoProduktu.setName(nazwaProduktu);              // nazwa produktu

        Long idProducenta = 1L;
        daneNowegoProduktu.setProducerId(idProducenta);         // ID producenta (Samsung = 1)

        // dodajemy atrybuty produktu jako mape
        Map<String, String> atrybuty = Map.of(
                "description", "Samsung smartwatch",
                "price", "299.99",
                "color", "Black"
        );
        daneNowegoProduktu.setAttributes(atrybuty);

        // zamieniamy obiekt na JSON
        String jsonDoWyslania = objectMapper.writeValueAsString(daneNowegoProduktu);

        // adres endpointu
        String adresEndpointu = "/api/products";

        // wysylamy POST z danymi produktu
        mockMvc.perform(post(adresEndpointu)
                        .contentType(MediaType.APPLICATION_JSON)              // typ: JSON
                        .content(jsonDoWyslania))                              // dane: JSON
                .andExpect(status().isCreated())                               // kod 201 Created
                .andExpect(jsonPath("$.name").value(nazwaProduktu))            // sprawdzamy nazwe
                .andExpect(jsonPath("$.producer.name").value("Samsung"))       // sprawdzamy producenta
                .andExpect(jsonPath("$.attributes.description").value("Samsung smartwatch")); // sprawdzamy atrybut
    }

    /**
     * Test: czy walidacja dziala - produkt bez nazwy powinien byc odrzucony.
     * Wysylamy produkt bez pola "name" i sprawdzamy ze dostajemy blad 400.
     */
    @Test
    void shouldFailValidationOnCreateWithoutName() throws Exception {
        // tworzymy produkt BEZ nazwy (tylko z ID producenta)
        ProductRequest daneBezNazwy = new ProductRequest();
        daneBezNazwy.setProducerId(1L);

        // zamieniamy na JSON
        String jsonDoWyslania = objectMapper.writeValueAsString(daneBezNazwy);

        // adres endpointu
        String adresEndpointu = "/api/products";

        // oczekiwany komunikat bledu walidacji
        String oczekiwanyKomunikat = "Product name is required";

        mockMvc.perform(post(adresEndpointu)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonDoWyslania))
                .andExpect(status().isBadRequest())                             // kod 400 (Bad Request)
                .andExpect(jsonPath("$.errors.name").value(oczekiwanyKomunikat)); // blad walidacji
    }

    /**
     * Test: czy mozna zaktualizowac istniejacy produkt.
     * Zmieniamy produkt o ID=1 na "Galaxy S24 Ultra" z nowymi atrybutami.
     */
    @Test
    void shouldUpdateProduct() throws Exception {
        // przygotowujemy nowe dane produktu
        ProductRequest noweDane = new ProductRequest();

        String nowaNazwa = "Galaxy S24 Ultra";
        noweDane.setName(nowaNazwa);                    // nowa nazwa

        Long idProducenta = 1L;
        noweDane.setProducerId(idProducenta);            // ten sam producent

        Map<String, String> noweAtrybuty = Map.of(
                "description", "Samsung ultra flagship",
                "price", "1199.99"
        );
        noweDane.setAttributes(noweAtrybuty);

        // zamieniamy na JSON
        String jsonDoWyslania = objectMapper.writeValueAsString(noweDane);

        // adres endpointu z ID produktu do aktualizacji
        String adresEndpointu = "/api/products/1";

        // wysylamy PUT z nowymi danymi
        mockMvc.perform(put(adresEndpointu)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonDoWyslania))
                .andExpect(status().isOk())                                      // kod 200
                .andExpect(jsonPath("$.name").value(nowaNazwa))                  // sprawdzamy nowa nazwe
                .andExpect(jsonPath("$.attributes.price").value("1199.99"));     // sprawdzamy nowa cene
    }

    /**
     * Test: czy mozna usunac produkt.
     * Najpierw tworzymy tymczasowy produkt, potem go usuwamy,
     * a na koniec sprawdzamy ze juz nie istnieje.
     */
    @Test
    void shouldDeleteProduct() throws Exception {
        // KROK 1: Tworzymy tymczasowy produkt do usuniecia
        ProductRequest daneTymczasowego = new ProductRequest();
        daneTymczasowego.setName("Temp Product");
        daneTymczasowego.setProducerId(1L);

        // zamieniamy na JSON
        String jsonDoWyslania = objectMapper.writeValueAsString(daneTymczasowego);

        // adres endpointu do tworzenia produktow
        String adresEndpointu = "/api/products";

        // wysylamy POST i zapisujemy odpowiedz (zeby odczytac ID nowego produktu)
        String odpowiedzJSON = mockMvc.perform(post(adresEndpointu)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonDoWyslania))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        // odczytujemy ID nowo utworzonego produktu z odpowiedzi JSON
        Long idNowegoProduktu = objectMapper.readTree(odpowiedzJSON).get("id").asLong();

        // KROK 2: Usuwamy utworzony produkt
        String adresUsuwania = "/api/products/" + idNowegoProduktu;

        mockMvc.perform(delete(adresUsuwania))
                .andExpect(status().isNoContent());  // kod 204 (usuniety pomyslnie)

        // KROK 3: Sprawdzamy ze produkt juz nie istnieje
        String adresSprawdzenia = "/api/products/" + idNowegoProduktu;

        mockMvc.perform(get(adresSprawdzenia))
                .andExpect(status().isNotFound());  // kod 404 (nie znaleziono - dobrze!)
    }

    /**
     * Test: czy filtrowanie po nazwie dziala.
     * Szukamy produktow zawierajacych "Galaxy" w nazwie.
     */
    @Test
    void shouldFilterProductsByName() throws Exception {
        // parametr filtrowania
        String szukanaFraza = "Galaxy";

        // adres endpointu
        String adresEndpointu = "/api/products";

        // wysylamy GET z parametrem name=Galaxy
        mockMvc.perform(get(adresEndpointu).param("name", szukanaFraza))
                .andExpect(status().isOk())
                // sprawdzamy czy pierwszy wynik zawiera "Galaxy" w nazwie
                .andExpect(jsonPath("$[0].name", containsString(szukanaFraza)));
    }

    /**
     * Test: czy filtrowanie po ID producenta dziala.
     * Szukamy produktow producenta o ID=3 (Sony).
     */
    @Test
    void shouldFilterProductsByProducerId() throws Exception {
        // ID producenta do filtrowania (Sony = 3)
        String idProducentaDoFiltrowania = "3";

        // oczekiwana nazwa producenta
        String oczekiwanyProducent = "Sony";

        // adres endpointu
        String adresEndpointu = "/api/products";

        // wysylamy GET z parametrem producerId=3
        mockMvc.perform(get(adresEndpointu).param("producerId", idProducentaDoFiltrowania))
                .andExpect(status().isOk())
                // sprawdzamy czy jest co najmniej 1 wynik
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))))
                // sprawdzamy czy producent to Sony
                .andExpect(jsonPath("$[0].producer.name").value(oczekiwanyProducent));
    }
}
