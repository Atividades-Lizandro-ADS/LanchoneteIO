package com.lanches.LanchoneteIO.service;

import com.lanches.LanchoneteIO.model.Usuario;
import com.lanches.LanchoneteIO.repository.UsuarioRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UsuarioService {
    @Autowired
    private UsuarioRepository userRepo;

    @Autowired
    private CarrinhoService carrinhoService;

    @Transactional
    public Usuario createUser(Usuario user){
        if(userRepo.existsByEmail(user.getEmail())){
            throw new RuntimeException("Email já Registrado");
        }

        Usuario newUser = userRepo.save(user);
        carrinhoService.createCartForUser(newUser);
        return newUser;
    }


    public Usuario getUserById(Long id) {
        return userRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));
    }

    public Usuario getUserByKeycloakId(String keycloakId) {
        return userRepo.findByKeycloakId(keycloakId)
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));
    }

    public Usuario getByEmail(String email) {
        return userRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));
    }

    public List<Usuario> listActives() {
        return userRepo.findByActiveTrue();
    }

    @Transactional
    public Usuario updateUser(String keycloakId, Usuario updatedUser) {
        Usuario usuario = userRepo.findByKeycloakId(keycloakId)
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));
        usuario.setName(updatedUser.getName());
        usuario.setPhoneNumber(updatedUser.getPhoneNumber());
        usuario.setAddress(updatedUser.getAddress());
        return userRepo.save(usuario);
    }

    @Transactional
    public void deleteUser(String keycloakId) {
        Usuario usuario = userRepo.findByKeycloakId(keycloakId)
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));
        userRepo.delete(usuario);
    }
}
