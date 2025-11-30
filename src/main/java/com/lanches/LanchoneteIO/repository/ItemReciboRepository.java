package com.lanches.LanchoneteIO.repository;

import com.lanches.LanchoneteIO.model.ItemRecibo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ItemReciboRepository extends JpaRepository<ItemRecibo, Long> {
    List<ItemRecibo> findByReceiptId(Long receiptId);

    List<ItemRecibo> findByProductId(Long productId);

    @Query("SELECT ir FROM ItemRecibo ir WHERE ir.receipt.id = :receiptId")
    List<ItemRecibo> listByReceiptId(
            @Param("receiptId") Long receiptId
    );

    @Query("SELECT ir FROM ItemRecibo ir WHERE ir.product.id = :productId ORDER BY ir.receipt.createdAt DESC")
    List<ItemRecibo> listItensByProduct(
            @Param("productId") Long productId
    );
}
