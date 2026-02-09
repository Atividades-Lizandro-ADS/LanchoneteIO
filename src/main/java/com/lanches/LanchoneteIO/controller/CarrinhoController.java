package com.lanches.LanchoneteIO.controller;

import com.lanches.LanchoneteIO.dto.CarrinhoDTO;
import com.lanches.LanchoneteIO.dto.ItemCarrinhoCreateDTO;
import com.lanches.LanchoneteIO.dto.ItemCarrinhoDTO;
import com.lanches.LanchoneteIO.model.Carrinho;
import com.lanches.LanchoneteIO.model.ItemCarrinho;
import com.lanches.LanchoneteIO.service.CarrinhoService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/carrinhos")
public class CarrinhoController {

    @Autowired
    private CarrinhoService cartService;

    @GetMapping("/usuario")
    public ResponseEntity<CarrinhoDTO> getCart(
            @AuthenticationPrincipal Jwt jwt
    ) {
        String keycloakId = jwt.getSubject();
        Carrinho cart = cartService.getCartByKeycloakUserId(keycloakId);
        return ResponseEntity.ok(convertToDTO(cart));
    }

    @PostMapping("/usuario/items")
    public ResponseEntity<CarrinhoDTO> addItem(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody ItemCarrinhoCreateDTO itemDTO) {
        String keycloakId = jwt.getSubject();
        Carrinho cart = cartService.addItem(keycloakId, itemDTO.getProductId(), itemDTO.getQuantity());
        return ResponseEntity.ok(convertToDTO(cart));
    }

    @DeleteMapping("/usuario/items/{itemId}")
    public ResponseEntity<CarrinhoDTO> removeItem(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable Long itemId) {
        String keycloakId = jwt.getSubject();
        Carrinho carrinho = cartService.removeItemFromCart(keycloakId, itemId);
        return ResponseEntity.ok(convertToDTO(carrinho));
    }

    @PutMapping("/usuario/{userId}/items/{itemId}")
    public ResponseEntity<CarrinhoDTO> updateItemQuantity(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable Long itemId,
            @RequestParam Integer newQuantity) {
        String keycloakId = jwt.getSubject();
        Carrinho carrinho = cartService.updateItemQuantity(keycloakId, itemId, newQuantity);
        return ResponseEntity.ok(convertToDTO(carrinho));
    }

    @GetMapping("/usuario/total")
    public ResponseEntity<BigDecimal> calcTotal(@AuthenticationPrincipal Jwt jwt) {
        String keycloakId = jwt.getSubject();
        BigDecimal total = cartService.calcTotal(keycloakId);
        return ResponseEntity.ok(total);
    }

    @GetMapping("/usuario/quantidade-itens")
    public ResponseEntity<Integer> calcTotalItens(@AuthenticationPrincipal Jwt jwt) {
        String keycloakId = jwt.getSubject();
        Integer totalItems = cartService.calcTotalItens(keycloakId);
        return ResponseEntity.ok(totalItems);
    }

    @DeleteMapping("/usuario/limpar")
    public ResponseEntity<Void> clearCart(@AuthenticationPrincipal Jwt jwt) {
        String keycloakId = jwt.getSubject();
        cartService.clearCart(keycloakId);
        return ResponseEntity.noContent().build();
    }

    private CarrinhoDTO convertToDTO(Carrinho carrinho) {
        CarrinhoDTO dto = new CarrinhoDTO();
        dto.setId(carrinho.getId());
        dto.setUserId(carrinho.getUser().getId());
        dto.setItems(carrinho.getItems().stream()
                .map(this::convertItemToDTO)
                .collect(Collectors.toList()));
        dto.setTotal(carrinho.getItems().stream()
                .map(item -> item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add));
        dto.setTotalItems(carrinho.getItems().stream()
                .mapToInt(ItemCarrinho::getQuantity)
                .sum());
        dto.setCreatedAt(carrinho.getCreatedAt());
        dto.setUpdatedAt(carrinho.getUpdatedAt());
        return dto;
    }

    private ItemCarrinhoDTO convertItemToDTO(ItemCarrinho item) {
        ItemCarrinhoDTO dto = new ItemCarrinhoDTO();
        dto.setId(item.getId());
        dto.setProductId(item.getProduct().getId());
        dto.setProductName(item.getProduct().getName());
        dto.setQuantity(item.getQuantity());
        dto.setUnitPrice(item.getUnitPrice());
        dto.setSubtotal(item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
        dto.setAddedAt(item.getAddedAt());
        return dto;
    }
}
