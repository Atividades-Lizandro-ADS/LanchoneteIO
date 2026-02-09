package com.lanches.LanchoneteIO.repository;

import com.lanches.LanchoneteIO.model.Recibo;
import com.lanches.LanchoneteIO.model.ReciboStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ReciboRepository extends JpaRepository<Recibo, Long> {
    List<Recibo> findByStatus(ReciboStatus status);

    List<Recibo> findByUserIdOrderByCreatedAtDesc(Long userId);

    List<Recibo> findByUserIdOrderByCreatedAtAsc(Long userId);

    List<Recibo> findByUserKeycloakIdOrderByCreatedAtDesc(String keycloakId);

    @Query("SELECT r FROM Recibo r WHERE r.createdAt BETWEEN :beginDate and :endDate ORDER BY r.createdAt DESC")
    List<Recibo> listReceiptsByPeriod(
            @Param("beginDate") LocalDateTime beginDate,
            @Param("endDate") LocalDateTime endDate
            );

    @Query("SELECT r FROM Recibo r WHERE r.user.id = :userId AND r.status = :status")
    List<Recibo> listByIdAndStatus(
            @Param("userId") Long userId,
            @Param("status") ReciboStatus status
    );
}
