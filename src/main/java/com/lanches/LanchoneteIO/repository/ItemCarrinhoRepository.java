package com.lanches.LanchoneteIO.repository;

import com.lanches.LanchoneteIO.model.ItemCarrinho;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ItemCarrinhoRepository extends JpaRepository<ItemCarrinho, Long> {
    List<ItemCarrinho> findByCartId(Long cartId);

    Optional<ItemCarrinho> findByCartIdAndProductId(Long cartId, Long productId);

    @Query("SELECT ic FROM ItemCarrinho ic WHERE ic.cart.id = :cartId AND ic.product.id = :productId")
    Optional<ItemCarrinho> searchItemOnCart(
            @Param("cartId") Long cartId,
            @Param("productId") Long productId
    );
}
