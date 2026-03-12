package com.catalog.repository;

// importujemy klase encji Producer i interfejs JpaRepository
import com.catalog.entity.Producer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Interfejs repozytorium dla encji Producer.
 * Repozytorium to taka "warstwa" ktora komunikuje sie z baza danych za nas.
 * Dzieki rozszerzeniu JpaRepository<Producer, Long> dostajemy za darmo wiele metod:
 * - findAll() - pobierz wszystkich producentow
 * - findById(id) - znajdz producenta po ID
 * - save(producer) - zapisz nowego lub zaktualizuj istniejacego producenta
 * - deleteById(id) - usun producenta po ID
 * - existsById(id) - sprawdz czy producent o danym ID istnieje
 * i wiele innych!
 *
 * @Repository - mowi Springowi ze ta klasa jest repozytorium (bean do obslugi bazy danych)
 */
@Repository
public interface ProducerRepository extends JpaRepository<Producer, Long> {

    /**
     * Metoda do wyszukiwania producenta po nazwie.
     * Spring Data JPA sam generuje zapytanie SQL na podstawie nazwy metody!
     * findByName -> SELECT * FROM producers WHERE name = ?
     * Zwraca Optional - czyli moze zwrocic producenta albo pusty wynik.
     */
    Optional<Producer> findByName(String name);
}
