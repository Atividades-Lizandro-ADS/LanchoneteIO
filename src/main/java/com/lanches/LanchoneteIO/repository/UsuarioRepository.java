package com.lanches.LanchoneteIO.repository;

import com.lanches.LanchoneteIO.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByEmail(String email);

    List<Usuario> findByActiveTrue();

    List<Usuario> findByActiveFalse();

    boolean existsByEmail(String email);

    Optional<Usuario> findByKeycloakId(String keycloakId);

    //@Query("SELECT u FROM Usuario u WHERE u.active = true ORDER BY u.createdAt DESC")
    //List<Usuario> listActiveOrdered();
}
