package com.catalog.controller;

// importy klas DTO i serwisu
import com.catalog.dto.ProductRequest;
import com.catalog.dto.ProductResponse;
import com.catalog.service.ProductService;
// import do walidacji
import jakarta.validation.Valid;
// importy Spring dla HTTP
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Kontroler REST API dla produktow.
 * Obsluguje wszystkie endpointy zwiazane z produktami:
 * - GET /api/products - lista wszystkich produktow (z opcjonalnym filtrowaniem)
 * - GET /api/products/{id} - szczegoly produktu
 * - POST /api/products - tworzenie nowego produktu
 * - PUT /api/products/{id} - aktualizacja produktu
 * - DELETE /api/products/{id} - usuwanie produktu
 *
 * @RestController - klasa obslugujaca zadania REST (zwraca JSON)
 * @RequestMapping("/api/products") - bazowy adres URL dla wszystkich endpointow
 */
@RestController
@RequestMapping("/api/products")
public class ProductController {

    // serwis produktow - wstrzykujemy przez konstruktor
    private final ProductService productService;

    /**
     * Konstruktor - Spring automatycznie wstrzyknie serwis.
     */
    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    /**
     * Endpoint GET /api/products - pobierz liste produktow.
     * Mozna opcjonalnie filtrowac po nazwie i/lub ID producenta.
     * Przyklady uzycia:
     * - GET /api/products - wszystkie produkty
     * - GET /api/products?name=Galaxy - produkty z "Galaxy" w nazwie
     * - GET /api/products?producerId=1 - produkty producenta o ID=1
     * - GET /api/products?name=Galaxy&producerId=1 - oba filtry naraz
     *
     * @RequestParam(required = false) - parametr opcjonalny z URL-a
     */
    @GetMapping
    public ResponseEntity<List<ProductResponse>> getAllProducts(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Long producerId) {

        // tworzymy zmienna na liste produktow - na poczatku jest pusta
        List<ProductResponse> listaProdukow;

        // sprawdzamy czy uzytkownik podal jakies filtry w parametrach URL
        boolean czyPodanoFiltry = (name != null || producerId != null);

        if (czyPodanoFiltry) {
            // jesli podano filtry - wyszukujemy z filtrami
            listaProdukow = productService.searchProducts(name, producerId);
        } else {
            // jesli nie podano filtrow - pobieramy wszystkie produkty
            listaProdukow = productService.getAllProducts();
        }

        // tworzymy odpowiedz HTTP z kodem 200 (OK) i lista produktow
        ResponseEntity<List<ProductResponse>> odpowiedz = ResponseEntity.ok(listaProdukow);

        return odpowiedz;
    }

    /**
     * Endpoint GET /api/products/{id} - pobierz produkt po ID.
     * @PathVariable - odczytuje wartosc {id} z adresu URL.
     */
    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse> getProductById(@PathVariable Long id) {
        // szukamy produktu po ID w serwisie
        ProductResponse znalezionyProdukt = productService.getProductById(id);

        // zwracamy produkt z kodem 200 (OK)
        ResponseEntity<ProductResponse> odpowiedz = ResponseEntity.ok(znalezionyProdukt);

        return odpowiedz;
    }

    /**
     * Endpoint POST /api/products - utworz nowy produkt.
     * Uzytkownik wysyla JSON z nazwa, ID producenta i opcjonalnie atrybutami.
     * @Valid - wlacza walidacje (sprawdza @NotBlank, @NotNull itd.)
     * @RequestBody - zamienia JSON na obiekt ProductRequest
     */
    @PostMapping
    public ResponseEntity<ProductResponse> createProduct(@Valid @RequestBody ProductRequest request) {
        // tworzymy produkt przez serwis
        ProductResponse utworzonyProdukt = productService.createProduct(request);

        // budujemy odpowiedz HTTP z kodem 201 (Created)
        ResponseEntity<ProductResponse> odpowiedz = ResponseEntity
                .status(HttpStatus.CREATED)
                .body(utworzonyProdukt);

        return odpowiedz;
    }

    /**
     * Endpoint PUT /api/products/{id} - zaktualizuj produkt.
     * Mozna zmienic nazwe, producenta i atrybuty.
     */
    @PutMapping("/{id}")
    public ResponseEntity<ProductResponse> updateProduct(
            @PathVariable Long id,
            @Valid @RequestBody ProductRequest request) {
        // aktualizujemy produkt w serwisie
        ProductResponse zaktualizowanyProdukt = productService.updateProduct(id, request);

        // zwracamy zaktualizowany produkt z kodem 200 (OK)
        ResponseEntity<ProductResponse> odpowiedz = ResponseEntity.ok(zaktualizowanyProdukt);

        return odpowiedz;
    }

    /**
     * Endpoint DELETE /api/products/{id} - usun produkt.
     * Zwraca kod 204 (No Content) - sukces bez zawartosci.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        // usuwamy produkt przez serwis
        productService.deleteProduct(id);

        // budujemy pusta odpowiedz z kodem 204 (No Content)
        ResponseEntity<Void> odpowiedz = ResponseEntity.noContent().build();

        return odpowiedz;
    }
}
