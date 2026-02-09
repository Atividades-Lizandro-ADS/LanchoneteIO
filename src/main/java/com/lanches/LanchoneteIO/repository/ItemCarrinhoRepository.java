package com.lanches.LanchoneteIO.repository;

import com.lanches.LanchoneteIO.model.ItemCarrinho;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ItemCarrinhoRepository extends JpaRepository<ItemCarrinho, Long> {
    List<ItemCarrinho> findByCartId(Long cartId);

    @Query("SELECT ic FROM ItemCarrinho ic WHERE ic.cart.id = :cartId AND ic.product.id = :productId")
    Optional<ItemCarrinho> searchItemOnCart(
            @Param("cartId") Long cartId,
            @Param("productId") Long productId
    );

    @Modifying
    @Query("DELETE FROM ItemCarrinho ic WHERE ic.cart.id = :cartId AND ic.product.id = :productId")
    void deleteByCartIdAndProductId(@Param("cartId") Long cartId, @Param("productId") Long productId);

    @Modifying
    @Transactional
    @Query("DELETE FROM ItemCarrinho ic WHERE ic.cart.id = :cartId")
    void deleteByCartId(@Param("cartId") Long cartId);
}
