package com.catalog.service;

// importy klas DTO (obiekty transferu danych)
import com.catalog.dto.ProductRequest;
import com.catalog.dto.ProductResponse;
import com.catalog.dto.ProducerResponse;
// importy klas encji (obiekty bazodanowe)
import com.catalog.entity.Producer;
import com.catalog.entity.Product;
import com.catalog.entity.ProductAttribute;
// importy repozytoriow do komunikacji z baza
import com.catalog.repository.ProducerRepository;
import com.catalog.repository.ProductRepository;
// importy Spring Framework
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// importy kolekcji Java
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Serwis (warstwa logiki biznesowej) dla produktow.
 * Odpowiada za cala logike zwiazana z produktami: tworzenie, edycja, usuwanie, wyszukiwanie.
 * Jest posrednikiem miedzy kontrolerem HTTP a baza danych (repozytorium).
 *
 * @Service - Spring automatycznie tworzy instancje tej klasy i zarzadza nia
 */
@Service
public class ProductService {

    // repozytoria do komunikacji z baza danych
    private final ProductRepository productRepository;      // do obslugi produktow
    private final ProducerRepository producerRepository;    // do obslugi producentow (potrzebne przy tworzeniu produktu)

    /**
     * Konstruktor - Spring automatycznie wstrzykuje oba repozytoria.
     * Dzieki temu mozemy uzywac ich w metodach ponizej.
     */
    public ProductService(ProductRepository productRepository, ProducerRepository producerRepository) {
        this.productRepository = productRepository;
        this.producerRepository = producerRepository;
    }

    /**
     * Pobierz liste WSZYSTKICH produktow z bazy danych.
     * Kazdy produkt jest zamieniany z encji na DTO odpowiedzi.
     */
    @Transactional(readOnly = true)
    public List<ProductResponse> getAllProducts() {
        // pobieramy wszystkie produkty z bazy danych
        List<Product> wszystkieProdukty = productRepository.findAll();

        // tworzymy pusta liste na wyniki
        List<ProductResponse> listaWynikow = new ArrayList<>();

        // petla po kazdym produkcie
        for (int i = 0; i < wszystkieProdukty.size(); i++) {
            Product produkt = wszystkieProdukty.get(i);
            ProductResponse odpowiedz = zamienProduktNaOdpowiedz(produkt);
            listaWynikow.add(odpowiedz);
        }

        return listaWynikow;
    }

    /**
     * Pobierz jeden produkt po jego ID.
     * Jesli produkt nie istnieje - zwracamy blad 404.
     */
    @Transactional(readOnly = true)
    public ProductResponse getProductById(Long id) {
        // szukamy produktu po ID
        Optional<Product> wynikSzukania = productRepository.findById(id);

        // sprawdzamy czy produkt zostal znaleziony
        if (wynikSzukania.isPresent()) {
            // jesli tak - pobieramy go i zamieniamy na DTO
            Product znalezionyProdukt = wynikSzukania.get();
            ProductResponse odpowiedz = zamienProduktNaOdpowiedz(znalezionyProdukt);
            return odpowiedz;
        } else {
            // jesli nie znaleziono - rzucamy wyjatek (blad 404)
            throw new ResourceNotFoundException("Product not found with id: " + id);
        }
    }

    /**
     * Pobierz produkty nalezace do konkretnego producenta.
     */
    @Transactional(readOnly = true)
    public List<ProductResponse> getProductsByProducerId(Long producerId) {
        // szukamy produktow po ID producenta
        List<Product> produktyProducenta = productRepository.findByProducerId(producerId);

        // tworzymy liste wynikow
        List<ProductResponse> listaWynikow = new ArrayList<>();

        // petla - zamieniamy kazdy produkt na DTO
        for (int i = 0; i < produktyProducenta.size(); i++) {
            Product produkt = produktyProducenta.get(i);
            ProductResponse odpowiedz = zamienProduktNaOdpowiedz(produkt);
            listaWynikow.add(odpowiedz);
        }

        return listaWynikow;
    }

    /**
     * Wyszukaj produkty na podstawie nazwy i/lub ID producenta.
     * Mozna filtrowac po samej nazwie, samym producencie, albo po obu naraz.
     * Jesli nie podano zadnych filtrow - zwracamy wszystkie produkty.
     */
    @Transactional(readOnly = true)
    public List<ProductResponse> searchProducts(String name, Long producerId) {
        // sprawdzamy jakie filtry podal uzytkownik

        if (name != null && producerId != null) {
            // PRZYPADEK 1: filtrowanie po nazwie I producencie jednoczesnie
            // pobieramy wszystkie produkty i filtrujemy recznie w petli
            List<Product> wszystkieProdukty = productRepository.findAll();
            List<ProductResponse> przefiltrowane = new ArrayList<>();

            for (int i = 0; i < wszystkieProdukty.size(); i++) {
                Product produkt = wszystkieProdukty.get(i);

                // sprawdzamy czy nazwa zawiera szukany tekst (bez rozrozniana wielkosci liter)
                String nazwaProduktMale = produkt.getName().toLowerCase();
                String szukanyTekstMale = name.toLowerCase();
                boolean czyNazwaPasuje = nazwaProduktMale.contains(szukanyTekstMale);

                // sprawdzamy czy ID producenta sie zgadza
                Long idProducentaProduktu = produkt.getProducer().getId();
                boolean czyProducentPasuje = idProducentaProduktu.equals(producerId);

                // dodajemy do wynikow tylko jesli oba warunki sa spelnione
                if (czyNazwaPasuje && czyProducentPasuje) {
                    ProductResponse odpowiedz = zamienProduktNaOdpowiedz(produkt);
                    przefiltrowane.add(odpowiedz);
                }
            }

            return przefiltrowane;

        } else if (name != null) {
            // PRZYPADEK 2: filtrowanie tylko po nazwie (bez rozrozniania wielkosci liter)
            List<Product> znalezione = productRepository.findByNameContainingIgnoreCase(name);
            List<ProductResponse> listaWynikow = new ArrayList<>();

            for (int i = 0; i < znalezione.size(); i++) {
                Product produkt = znalezione.get(i);
                ProductResponse odpowiedz = zamienProduktNaOdpowiedz(produkt);
                listaWynikow.add(odpowiedz);
            }

            return listaWynikow;

        } else if (producerId != null) {
            // PRZYPADEK 3: filtrowanie tylko po ID producenta
            List<Product> produktyProducenta = productRepository.findByProducerId(producerId);
            List<ProductResponse> listaWynikow = new ArrayList<>();

            for (int i = 0; i < produktyProducenta.size(); i++) {
                Product produkt = produktyProducenta.get(i);
                ProductResponse odpowiedz = zamienProduktNaOdpowiedz(produkt);
                listaWynikow.add(odpowiedz);
            }

            return listaWynikow;
        }

        // PRZYPADEK 4: brak filtrow - zwracamy wszystko
        return getAllProducts();
    }

    /**
     * Utworz nowy produkt w bazie danych.
     * Najpierw sprawdzamy czy producent istnieje, potem tworzymy produkt i jego atrybuty.
     */
    @Transactional
    public ProductResponse createProduct(ProductRequest request) {
        // najpierw szukamy producenta po ID
        Long idProducenta = request.getProducerId();
        Optional<Producer> wynikSzukaniaProducenta = producerRepository.findById(idProducenta);

        // sprawdzamy czy producent istnieje
        if (!wynikSzukaniaProducenta.isPresent()) {
            throw new ResourceNotFoundException("Producer not found with id: " + idProducenta);
        }

        // pobieramy znalezionego producenta
        Producer producent = wynikSzukaniaProducenta.get();

        // tworzymy nowy obiekt produktu
        Product nowyProdukt = new Product();
        nowyProdukt.setName(request.getName());    // ustawiamy nazwe
        nowyProdukt.setProducer(producent);         // ustawiamy producenta

        // sprawdzamy czy uzytkownik podal jakies atrybuty
        Map<String, String> atrybutyZZadania = request.getAttributes();

        if (atrybutyZZadania != null) {
            // iterujemy po mapie atrybutow (klucz -> wartosc)
            for (Map.Entry<String, String> para : atrybutyZZadania.entrySet()) {
                // pobieramy nazwe i wartosc atrybutu
                String nazwaAtrybutu = para.getKey();
                String wartoscAtrybutu = para.getValue();

                // tworzymy nowy obiekt atrybutu
                ProductAttribute nowyAtrybut = new ProductAttribute();
                nowyAtrybut.setAttributeName(nazwaAtrybutu);     // np. "kolor"
                nowyAtrybut.setAttributeValue(wartoscAtrybutu);  // np. "czerwony"
                nowyAtrybut.setProduct(nowyProdukt);              // laczmy atrybut z produktem

                // dodajemy atrybut do listy atrybutow produktu
                nowyProdukt.getAttributes().add(nowyAtrybut);
            }
        }

        // zapisujemy produkt do bazy (atrybuty zapisza sie automatycznie dzieki CascadeType.ALL)
        Product zapisanyProdukt = productRepository.save(nowyProdukt);

        // zamieniamy na DTO odpowiedzi i zwracamy
        ProductResponse odpowiedz = zamienProduktNaOdpowiedz(zapisanyProdukt);
        return odpowiedz;
    }

    /**
     * Zaktualizuj istniejacy produkt.
     * Mozna zmienic nazwe, producenta i/lub atrybuty.
     */
    @Transactional
    public ProductResponse updateProduct(Long id, ProductRequest request) {
        // szukamy produktu po ID
        Optional<Product> wynikSzukania = productRepository.findById(id);

        // sprawdzamy czy produkt istnieje
        if (!wynikSzukania.isPresent()) {
            throw new ResourceNotFoundException("Product not found with id: " + id);
        }

        // pobieramy znaleziony produkt
        Product produkt = wynikSzukania.get();

        // aktualizujemy nazwe jesli podano nowa
        String nowaNazwa = request.getName();
        if (nowaNazwa != null) {
            produkt.setName(nowaNazwa);
        }

        // aktualizujemy producenta jesli podano nowe ID
        Long noweIdProducenta = request.getProducerId();
        if (noweIdProducenta != null) {
            // szukamy nowego producenta
            Optional<Producer> szukanyProducent = producerRepository.findById(noweIdProducenta);

            if (!szukanyProducent.isPresent()) {
                throw new ResourceNotFoundException("Producer not found with id: " + noweIdProducenta);
            }

            Producer nowyProducent = szukanyProducent.get();
            produkt.setProducer(nowyProducent);
        }

        // aktualizujemy atrybuty jesli podano nowe
        Map<String, String> noweAtrybuty = request.getAttributes();
        if (noweAtrybuty != null) {
            // czyscimy stare atrybuty (orphanRemoval = true usunie je z bazy)
            produkt.getAttributes().clear();
            // wymuszamy wykonanie DELETE zanim dodamy nowe atrybuty
            // (bez tego Hibernate moze probowac INSERT przed DELETE i dostaniemy blad unikalnosci)
            productRepository.flush();

            // dodajemy nowe atrybuty w petli
            for (Map.Entry<String, String> para : noweAtrybuty.entrySet()) {
                String nazwaAtrybutu = para.getKey();
                String wartoscAtrybutu = para.getValue();

                ProductAttribute nowyAtrybut = new ProductAttribute();
                nowyAtrybut.setAttributeName(nazwaAtrybutu);
                nowyAtrybut.setAttributeValue(wartoscAtrybutu);
                nowyAtrybut.setProduct(produkt);

                produkt.getAttributes().add(nowyAtrybut);
            }
        }

        // zapisujemy zaktualizowany produkt
        Product zapisanyProdukt = productRepository.save(produkt);

        // zamieniamy na DTO i zwracamy
        ProductResponse odpowiedz = zamienProduktNaOdpowiedz(zapisanyProdukt);
        return odpowiedz;
    }

    /**
     * Usun produkt z bazy danych po jego ID.
     * Jesli produkt nie istnieje - rzucamy blad 404.
     */
    @Transactional
    public void deleteProduct(Long id) {
        // sprawdzamy czy produkt istnieje
        boolean czyIstnieje = productRepository.existsById(id);

        if (!czyIstnieje) {
            throw new ResourceNotFoundException("Product not found with id: " + id);
        }

        // usuwamy produkt (atrybuty usuniete automatycznie dzieki kaskadzie)
        productRepository.deleteById(id);
    }

    /**
     * Metoda pomocnicza - zamienia encje Product na obiekt ProductResponse (DTO).
     * Kopiujemy dane produktu, dane producenta i atrybuty do obiektu odpowiedzi.
     */
    private ProductResponse zamienProduktNaOdpowiedz(Product produkt) {
        // tworzymy obiekt odpowiedzi dla produktu
        ProductResponse odpowiedz = new ProductResponse();

        // kopiujemy podstawowe dane produktu
        odpowiedz.setId(produkt.getId());
        odpowiedz.setName(produkt.getName());
        odpowiedz.setCreatedAt(produkt.getCreatedAt());
        odpowiedz.setUpdatedAt(produkt.getUpdatedAt());

        // teraz tworzymy obiekt odpowiedzi dla producenta (zagniezdzone dane)
        Producer producentProduktu = produkt.getProducer();

        ProducerResponse odpowiedzProducenta = new ProducerResponse();
        odpowiedzProducenta.setId(producentProduktu.getId());
        odpowiedzProducenta.setName(producentProduktu.getName());
        odpowiedzProducenta.setCreatedAt(producentProduktu.getCreatedAt());
        odpowiedzProducenta.setUpdatedAt(producentProduktu.getUpdatedAt());

        // ustawiamy producenta w odpowiedzi produktu
        odpowiedz.setProducer(odpowiedzProducenta);

        // teraz zamieniamy liste atrybutow na mape (klucz -> wartosc)
        // LinkedHashMap zachowuje kolejnosc dodawania elementow
        List<ProductAttribute> listaAtrybutow = produkt.getAttributes();
        Map<String, String> mapaAtrybutow = new LinkedHashMap<>();

        for (int i = 0; i < listaAtrybutow.size(); i++) {
            ProductAttribute atrybut = listaAtrybutow.get(i);
            String nazwaAtrybutu = atrybut.getAttributeName();
            String wartoscAtrybutu = atrybut.getAttributeValue();
            mapaAtrybutow.put(nazwaAtrybutu, wartoscAtrybutu);
        }

        odpowiedz.setAttributes(mapaAtrybutow);

        return odpowiedz;
    }
}
