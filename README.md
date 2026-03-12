# Katalog Produktow - REST API

## Co to w ogole jest?

To jest moj projekt - aplikacja do zarzadzania katalogiem produktow. Napisalem ja w Javie przy uzyciu frameworka Spring Boot.
W skrocie - to jest serwer ktory udostepnia API (czyli taki interfejs do komunikacji) przez HTTP. Mozna do niego wysylac
zadania (requesty) i on odpowiada danymi w formacie JSON.

Aplikacja pozwala na:
- dodawanie nowych produktow i producentow
- przegladanie listy produktow i producentow
- edytowanie istniejacych produktow i producentow
- usuwanie produktow i producentow
- wyszukiwanie produktow po nazwie albo po producencie

Kazdy produkt moze miec dowolna liczbe atrybutow (np. kolor, cena, waga, opis itd.) - to jest zrobione
przy uzyciu wzorca EAV (Entity-Attribute-Value), czyli atrybuty nie sa "na sztywno" w tabeli produktow,
tylko sa przechowywane w osobnej tabeli jako pary klucz-wartosc. Dzieki temu mozna dodac do produktu
2 atrybuty albo 200 - bez zmieniania struktury bazy danych.

---

## Jakich technologii uzylem?

- **Java 21** - jezyk programowania w ktorym napisany jest caly projekt
- **Spring Boot 3.4.3** - framework ktory ulatwia tworzenie aplikacji webowych w Javie
  (automatycznie konfiguruje wiekszosc rzeczy za nas)
- **Spring Data JPA** - warstwa dostepu do bazy danych (nie musimy pisac SQL-a recznie,
  framwork robi to za nas)
- **Hibernate** - ORM (Object-Relational Mapping) - zamienia obiekty Java na rekordy w bazie
  danych i odwrotnie
- **H2 Database** - baza danych ktora dziala w pamieci RAM (nie trzeba nic instalowac,
  dane znikaja po wylaczeniu aplikacji - idealne do testow i rozwoju)
- **Liquibase** - narzedzie do zarzadzania schematem bazy danych (tworzenie tabel, dodawanie
  kolumn itd.) - zamiast pisac SQL recznie, opisujemy zmiany w plikach XML
- **Maven** - narzedzie do budowania projektu i zarzadzania zaleznosciami (bibliotekami)
- **JUnit 5** - framework do pisania testow
- **MockMvc** - narzedzie Spring do testowania endpointow HTTP bez uruchamiania prawdziwego serwera

---

## Co jest potrzebne zeby uruchomic?

Zeby uruchomic ten projekt potrzebujesz:
1. **Java 21** (albo nowsza) - mozna sciagnac z https://adoptium.net/
2. **Maven 3.9+** - mozna sciagnac z https://maven.apache.org/

Sprawdz czy masz zainstalowane wpisujac w terminalu:
```bash
java -version
mvn -version
```

Jesli oba komendy sie wykonaja i pokaza wersje - jestes gotowy.

---

## Jak uruchomic?

### Krok 1: Zbuduj projekt

Otwierasz terminal w folderze projektu i wpisujesz:

```bash
mvn clean install
```

To sciagnie wszystkie potrzebne biblioteki (zaleznie od internetu moze trwac chwile za pierwszym razem)
i skompiluje caly projekt. Jesli wszystko jest OK, powinienes zobaczyc "BUILD SUCCESS" na koncu.

### Krok 2: Uruchom aplikacje

```bash
mvn spring-boot:run
```

Po chwili powinienes zobaczyc w terminalu cos w stylu:
```
Started CatalogApplication in X.XXX seconds
```

To znaczy ze aplikacja dziala! Serwer jest dostepny pod adresem **http://localhost:8080**.

### Krok 3: Testuj API

Mozesz testowac API przy uzyciu:
- **curl** - narzedzie w terminalu (przyklady nizej)
- **Postman** - aplikacja z interfejsem graficznym do testowania API
- **przegladarka** - do prostych zadan GET (wystarczy wkleic adres URL)

### Krok 4: Uruchom testy

```bash
mvn test
```

To uruchomi wszystkie testy automatyczne i powie ci czy wszystko dziala poprawnie.

---

## Struktura projektu - co gdzie jest

```
src/
  main/
    java/com/catalog/
      CatalogApplication.java          <- glowna klasa startowa aplikacji
      entity/
        Producer.java                  <- encja producenta (tabela w bazie)
        Product.java                   <- encja produktu (tabela w bazie)
        ProductAttribute.java          <- encja atrybutu produktu (tabela w bazie)
      dto/
        ProducerRequest.java           <- dane wejsciowe producenta (co wysyla uzytkownik)
        ProducerResponse.java          <- dane wyjsciowe producenta (co zwraca API)
        ProductRequest.java            <- dane wejsciowe produktu
        ProductResponse.java           <- dane wyjsciowe produktu
      repository/
        ProducerRepository.java        <- interfejs do komunikacji z baza (producenci)
        ProductRepository.java         <- interfejs do komunikacji z baza (produkty)
      service/
        ProducerService.java           <- logika biznesowa producentow
        ProductService.java            <- logika biznesowa produktow
        ResourceNotFoundException.java <- wyjatek gdy zasob nie istnieje (404)
      controller/
        ProducerController.java        <- endpointy HTTP dla producentow
        ProductController.java         <- endpointy HTTP dla produktow
        GlobalExceptionHandler.java    <- obsluga bledow (ladne odpowiedzi JSON)
    resources/
      application.yml                  <- konfiguracja aplikacji
      db/changelog/
        db.changelog-master.xml        <- glowny plik Liquibase
        changes/
          001-initial-schema.xml       <- tworzenie tabel w bazie
          002-sample-data.xml          <- przykladowe dane do testowania
  test/
    java/com/catalog/controller/
      ProducerControllerTest.java      <- testy endpointow producentow
      ProductControllerTest.java       <- testy endpointow produktow
```

---

## Endpointy API - lista wszystkich adresow

### Produkty

| Metoda HTTP | Adres URL              | Co robi                                      |
|-------------|------------------------|-----------------------------------------------|
| GET         | `/api/products`        | Pobiera liste wszystkich produktow            |
| GET         | `/api/products/{id}`   | Pobiera jeden produkt po jego ID              |
| POST        | `/api/products`        | Tworzy nowy produkt                           |
| PUT         | `/api/products/{id}`   | Aktualizuje istniejacy produkt                |
| DELETE      | `/api/products/{id}`   | Usuwa produkt                                 |

**Filtrowanie produktow** (parametry w URL przy GET /api/products):
- `name` - filtruj po nazwie produktu (nie rozroznia wielkich/malych liter, szuka czesciowego dopasowania)
- `producerId` - filtruj po ID producenta

Przyklady filtrowania:
- `GET /api/products?name=Galaxy` - produkty z "Galaxy" w nazwie
- `GET /api/products?producerId=1` - produkty producenta o ID=1
- `GET /api/products?name=Galaxy&producerId=1` - oba filtry naraz

### Producenci

| Metoda HTTP | Adres URL               | Co robi                                      |
|-------------|-------------------------|-----------------------------------------------|
| GET         | `/api/producers`        | Pobiera liste wszystkich producentow          |
| GET         | `/api/producers/{id}`   | Pobiera jednego producenta po ID              |
| POST        | `/api/producers`        | Tworzy nowego producenta                      |
| PUT         | `/api/producers/{id}`   | Aktualizuje producenta                        |
| DELETE      | `/api/producers/{id}`   | Usuwa producenta                              |

---

## Przyklady uzycia - jak wysylac zadania do API

### Pobranie listy wszystkich produktow

To najprostsze zadanie - po prostu wysylamy GET:

```bash
curl http://localhost:8080/api/products
```

Odpowiedz bedzie wygladac mniej wiecej tak (format JSON):
```json
[
  {
    "id": 1,
    "name": "Galaxy S24",
    "producer": {
      "id": 1,
      "name": "Samsung",
      "createdAt": "2025-01-01T00:00:00",
      "updatedAt": "2025-01-01T00:00:00"
    },
    "attributes": {
      "description": "Samsung flagship smartphone",
      "price": "899.99",
      "color": "Titanium Gray"
    },
    "createdAt": "2025-01-01T00:00:00",
    "updatedAt": "2025-01-01T00:00:00"
  }
]
```

### Pobranie jednego produktu po ID

```bash
curl http://localhost:8080/api/products/1
```

### Wyszukiwanie produktow po nazwie

```bash
curl "http://localhost:8080/api/products?name=Galaxy"
```

### Wyszukiwanie produktow po ID producenta

```bash
curl "http://localhost:8080/api/products?producerId=1"
```

### Tworzenie nowego produktu

Wysylamy POST z danymi w formacie JSON:

```bash
curl -X POST http://localhost:8080/api/products \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Galaxy S24",
    "producerId": 1,
    "attributes": {
      "description": "Samsung flagship smartphone",
      "price": "899.99",
      "color": "Titanium Gray",
      "weight": "167g",
      "material": "Titanium",
      "warranty_period": "24 months"
    }
  }'
```

Wazne rzeczy:
- `name` - nazwa produktu (wymagane pole!)
- `producerId` - ID producenta ktory juz istnieje w bazie (wymagane!)
- `attributes` - mapa atrybutow (opcjonalne) - mozna dodac dowolna ilosc par klucz-wartosc

Jesli wszystko jest OK, dostaniesz odpowiedz z kodem 201 (Created) i danymi nowego produktu.

### Aktualizacja produktu

```bash
curl -X PUT http://localhost:8080/api/products/1 \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Galaxy S24 Ultra",
    "producerId": 1,
    "attributes": {
      "description": "Samsung ultra flagship",
      "price": "1199.99"
    }
  }'
```

Przy aktualizacji mozna podac tylko te pola ktore chcemy zmienic.
Jesli podamy nowe atrybuty - stare zostana zastapione nowymi.

### Usuwanie produktu

```bash
curl -X DELETE http://localhost:8080/api/products/1
```

Dostaniesz pusta odpowiedz z kodem 204 (No Content) - to znaczy ze produkt zostal usuniety.

### Tworzenie nowego producenta

```bash
curl -X POST http://localhost:8080/api/producers \
  -H "Content-Type: application/json" \
  -d '{
    "name": "LG Electronics"
  }'
```

### Pobranie listy producentow

```bash
curl http://localhost:8080/api/producers
```

---

## Konsola H2 - podglad bazy danych

Kiedy aplikacja dziala, mozesz wejsc na **http://localhost:8080/h2-console** w przegladarce
i zobaczyc co jest w bazie danych. To bardzo przydatne do debugowania.

Dane logowania:
- **JDBC URL**: `jdbc:h2:mem:catalogdb`
- **Username**: `sa`
- **Password**: (zostawiamy puste - nie ma hasla)

Po zalogowaniu zobaczysz tabele: PRODUCERS, PRODUCTS, PRODUCT_ATTRIBUTES
i bedziesz mogl przegladac dane oraz wykonywac zapytania SQL.

---

## Kody odpowiedzi HTTP - co znacza

| Kod | Nazwa          | Kiedy jest zwracany                                      |
|-----|----------------|----------------------------------------------------------|
| 200 | OK             | Wszystko OK - dane zostaly pobrane/zaktualizowane        |
| 201 | Created        | Nowy zasob zostal utworzony (po POST)                    |
| 204 | No Content     | Zasob zostal usuniety (po DELETE)                        |
| 400 | Bad Request    | Nieprawidlowe dane wejsciowe (np. brak wymaganego pola) |
| 404 | Not Found      | Zasob o podanym ID nie istnieje                          |
| 500 | Server Error   | Cos poszlo nie tak po stronie serwera (blad wewnetrzny)  |

---

## Przykladowe dane testowe

Aplikacja automatycznie laduje przykladowe dane przy starcie (dzieki Liquibase). Sa to:

**Producenci:**
1. Samsung
2. Apple
3. Sony

**Produkty:**
1. Galaxy S24 (Samsung) - z atrybutami: opis, cena, kolor, waga, material, gwarancja
2. iPhone 15 Pro (Apple) - z atrybutami: opis, cena, kolor, waga, material, gwarancja
3. WH-1000XM5 (Sony) - z atrybutami: opis, cena, kolor, typ, anc
4. Galaxy Tab S9 (Samsung) - z atrybutami: opis, cena, kolor, rozmiar_ekranu, rysik

Dzieki tym danym od razu po uruchomieniu mozesz testowac API bez koniecznosci recznego dodawania danych.

---

## Jak dzialaja warstwy aplikacji

Aplikacja jest zbudowana z kilku warstw (kazda ma swoje zadanie):

```
Uzytkownik (przegladarka/Postman/curl)
        |
        v
  KONTROLER (Controller)      <- odbiera zadanie HTTP, sprawdza poprawnosc danych
        |
        v
  SERWIS (Service)            <- logika biznesowa (tworzenie, edycja, usuwanie)
        |
        v
  REPOZYTORIUM (Repository)   <- komunikacja z baza danych
        |
        v
  BAZA DANYCH (H2)            <- przechowuje dane
```

1. **Kontroler** - przyjmuje zadanie HTTP od uzytkownika (np. "daj mi produkt o ID=1"),
   sprawdza czy dane sa poprawne (walidacja) i przekazuje dalej do serwisu.

2. **Serwis** - zawiera logike biznesowa. Np. "zeby utworzyc produkt, najpierw sprawdz
   czy producent istnieje, potem zapisz produkt i jego atrybuty". Serwis uzywa
   repozytorium do komunikacji z baza.

3. **Repozytorium** - interfejs ktory Spring automatycznie implementuje. Udostepnia
   metody typu findAll(), findById(), save(), deleteById() bez pisania SQL-a.

4. **Baza danych** - H2 dzialajaca w pamieci. Schemat tworzony automatycznie
   przez Liquibase przy starcie aplikacji.

---

## Obsluga bledow

Aplikacja ma globalny handler bledow (GlobalExceptionHandler) ktory przechwytuje
wyjatki i zamienia je na ladne odpowiedzi JSON.

Przyklad bledu 404 (zasob nie znaleziony):
```json
{
  "timestamp": "2025-01-01T12:00:00",
  "status": 404,
  "error": "Not Found",
  "message": "Product not found with id: 999"
}
```

Przyklad bledu walidacji 400:
```json
{
  "timestamp": "2025-01-01T12:00:00",
  "status": 400,
  "error": "Validation Failed",
  "errors": {
    "name": "Product name is required"
  }
}
```
