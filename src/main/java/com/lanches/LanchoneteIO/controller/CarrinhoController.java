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
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/carrinhos")
public class CarrinhoController {

    @Autowired
    private CarrinhoService cartService;

    @GetMapping("/usuario/{userId}")
    public ResponseEntity<CarrinhoDTO> getCart(@PathVariable Long userId) {
        Carrinho cart = cartService.getCartByUserId(userId);
        return ResponseEntity.ok(convertToDTO(cart));
    }

    @PostMapping("/usuario/{userId}/items")
    public ResponseEntity<CarrinhoDTO> addItem(
            @PathVariable Long userId,
            @Valid @RequestBody ItemCarrinhoCreateDTO itemDTO) {
        Carrinho cart = cartService.addItem(userId, itemDTO.getProductId(), itemDTO.getQuantity());
        return ResponseEntity.ok(convertToDTO(cart));
    }

    @DeleteMapping("/usuario/{userId}/items/{itemId}")
    public ResponseEntity<CarrinhoDTO> removeItem(
            @PathVariable Long userId,
            @PathVariable Long itemId) {
        Carrinho carrinho = cartService.removeItemFromCart(userId, itemId);
        return ResponseEntity.ok(convertToDTO(carrinho));
    }

    @PutMapping("/usuario/{userId}/items/{itemId}")
    public ResponseEntity<CarrinhoDTO> updateItemQuantity(
            @PathVariable Long userId,
            @PathVariable Long itemId,
            @RequestParam Integer newQuantity) {
        Carrinho carrinho = cartService.updateItemQuantity(userId, itemId, newQuantity);
        return ResponseEntity.ok(convertToDTO(carrinho));
    }

    @GetMapping("/usuario/{userId}/total")
    public ResponseEntity<BigDecimal> calcTotal(@PathVariable Long userId) {
        BigDecimal total = cartService.calcTotal(userId);
        return ResponseEntity.ok(total);
    }

    @GetMapping("/usuario/{userId}/quantidade-itens")
    public ResponseEntity<Integer> calcTotalItens(@PathVariable Long userId) {
        Integer totalItems = cartService.calcTotalItens(userId);
        return ResponseEntity.ok(totalItems);
    }

    @DeleteMapping("/usuario/{userId}/limpar")
    public ResponseEntity<Void> clearCart(@PathVariable Long userId) {
        cartService.clearCart(userId);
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
