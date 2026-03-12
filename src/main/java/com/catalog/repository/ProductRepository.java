package com.catalog.repository;

// importy potrzebne do repozytorium
import com.catalog.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Interfejs repozytorium dla encji Product.
 * Rozszerzamy JpaRepository (podstawowe operacje CRUD) oraz JpaSpecificationExecutor
 * (pozwala na zaawansowane filtrowanie i wyszukiwanie).
 *
 * Spring Data JPA automatycznie implementuje ten interfejs za nas -
 * nie musimy pisac zadnego kodu SQL!
 */
@Repository
public interface ProductRepository extends JpaRepository<Product, Long>, JpaSpecificationExecutor<Product> {

    /**
     * Znajdz wszystkie produkty danego producenta.
     * Spring sam generuje zapytanie: SELECT * FROM products WHERE producer_id = ?
     * Zwraca liste produktow (moze byc pusta jesli producent nie ma produktow).
     */
    List<Product> findByProducerId(Long producerId);

    /**
     * Wyszukaj produkty ktorych nazwa zawiera podany tekst (bez rozrozniania wielkosci liter).
     * Spring generuje: SELECT * FROM products WHERE LOWER(name) LIKE LOWER('%tekst%')
     * Przydatne do wyszukiwarki produktow.
     */
    List<Product> findByNameContainingIgnoreCase(String name);
}
