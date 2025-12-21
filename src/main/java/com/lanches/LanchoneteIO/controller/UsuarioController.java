package com.lanches.LanchoneteIO.controller;

import com.lanches.LanchoneteIO.dto.UsuarioCreateDTO;
import com.lanches.LanchoneteIO.dto.UsuarioDTO;
import com.lanches.LanchoneteIO.model.Recibo;
import com.lanches.LanchoneteIO.model.Usuario;
import com.lanches.LanchoneteIO.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {
    @Autowired
    private UsuarioService userService;

    @PostMapping
    public ResponseEntity<UsuarioDTO> createUser(@Valid @RequestBody UsuarioCreateDTO user){
        Usuario newUser = new Usuario();
        newUser.setName(user.getName());
        newUser.setEmail(user.getEmail());
        newUser.setPhoneNumber(user.getPhoneNumber());
        newUser.setAddress(user.getAddress());

        Usuario savedUser = userService.createUser(newUser);
        return ResponseEntity.status(HttpStatus.CREATED).body(convertToDTO(savedUser));
    }

    @GetMapping("/{id}")
    public ResponseEntity<UsuarioDTO> obterUsuario(@PathVariable Long id) {
        Usuario user = userService.getUserById(id);
        return ResponseEntity.ok(convertToDTO(user));
    }

    @GetMapping("/email/{email}")
    public ResponseEntity<UsuarioDTO> getByEmail(@PathVariable String email) {
        Usuario user = userService.getByEmail(email);
        return ResponseEntity.ok(convertToDTO(user));
    }

    @GetMapping
    public ResponseEntity<List<UsuarioDTO>> listActives() {
        List<Usuario> users = userService.listActives();
        List<UsuarioDTO> dtos = users.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @PutMapping("/{id}")
    public ResponseEntity<UsuarioDTO> updateUser(@PathVariable Long id, @Valid @RequestBody UsuarioCreateDTO userUpdateDTO) {
        Usuario updatedUser = new Usuario();


        updatedUser.setName(userUpdateDTO.getName());
        updatedUser.setEmail(userUpdateDTO.getEmail());
        updatedUser.setPhoneNumber(userUpdateDTO.getPhoneNumber());
        updatedUser.setAddress(userUpdateDTO.getAddress());

        Usuario updateUserSave = userService.updateUser(id, updatedUser);
        return ResponseEntity.ok(convertToDTO(updateUserSave));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletarUsuario(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    private UsuarioDTO convertToDTO(Usuario usuario) {
        UsuarioDTO dto = new UsuarioDTO();
        dto.setId(usuario.getId());
        dto.setName(usuario.getName());
        dto.setEmail(usuario.getEmail());
        dto.setPhoneNumber(usuario.getPhoneNumber());
        dto.setAddress(usuario.getAddress());
        dto.setActive(usuario.getActive());
        dto.setCreatedAt(usuario.getCreatedAt());
        dto.setCartId(usuario.getCart() != null ? usuario.getCart().getId() : null);
        dto.setReceiptIds(usuario.getReceipts().stream()
                .map(Recibo::getId)
                .collect(Collectors.toList()));
        return dto;
    }
}
