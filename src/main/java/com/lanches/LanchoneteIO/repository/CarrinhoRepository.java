package com.lanches.LanchoneteIO.repository;

import com.lanches.LanchoneteIO.model.Carrinho;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CarrinhoRepository extends JpaRepository<Carrinho,Long> {
    Optional<Carrinho> findByUserId(Long userId);

    Optional<Carrinho> findByUserKeycloakId(String keicloakId);

    @Query("SELECT c FROM Carrinho c WHERE c.user.id = :userId")
    Optional<Carrinho> buscarPorUsuarioId(@Param("userId") Long userId);
}
