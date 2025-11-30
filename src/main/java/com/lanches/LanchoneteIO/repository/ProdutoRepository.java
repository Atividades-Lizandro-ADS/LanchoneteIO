package com.lanches.LanchoneteIO.repository;

import com.lanches.LanchoneteIO.model.Produto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProdutoRepository extends JpaRepository<Produto,Long> {

    List<Produto> findByAvailableTrue();

    List<Produto> findByAvailableFalse();

    List<Produto> findByNameContainingIgnoreCase(String name);

    @Query("SELECT p FROM Produto p WHERE p.available = true ORDER BY p.name ASC")
    List<Produto> listAvailableOrdered();

    @Query("SELECT p FROM Produto p WHERE p.price BETWEEN :minPrice AND :maxPrice")
    List<Produto> searchByPriceInterval(
            @Param("minPrice") java.math.BigDecimal minPrice,
            @Param("maxPrice") java.math.BigDecimal maxPrice
    );
}
