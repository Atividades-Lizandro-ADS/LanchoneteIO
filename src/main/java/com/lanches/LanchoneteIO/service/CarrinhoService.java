package com.lanches.LanchoneteIO.service;

import com.lanches.LanchoneteIO.model.Carrinho;
import com.lanches.LanchoneteIO.model.ItemCarrinho;
import com.lanches.LanchoneteIO.model.Produto;
import com.lanches.LanchoneteIO.model.Usuario;
import com.lanches.LanchoneteIO.repository.CarrinhoRepository;
import com.lanches.LanchoneteIO.repository.ItemCarrinhoRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class CarrinhoService {
    @Autowired
    private CarrinhoRepository cartRepository;

    @Autowired
    private ProdutoService produtoService;

    @Autowired
    private ItemCarrinhoRepository itemCartRepository;

    public Carrinho createCartForUser(Usuario user){
        Carrinho cart = new Carrinho();
        cart.setUser(user);
        return cartRepository.save(cart);
    }

    public Carrinho getCartByUserId(Long userId){
        return cartRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Carrinho Não Encontrado"));
    }

    public Carrinho getCartByKeycloakUserId(String keycloakId){
        return cartRepository.findByUserKeycloakId(keycloakId)
                .orElseThrow(() -> new RuntimeException("Carrinho Não Encontrado"));
    }

    @Transactional
    public Carrinho addItem(String keycloakId, Long prodId, Integer quantity){
        Carrinho cart = getCartByKeycloakUserId(keycloakId);
        Produto prod = produtoService.getProductById(prodId);

        produtoService.validateQuantity(quantity, prod.getMaxLimit());

        if(!prod.getAvailable()){
            throw  new RuntimeException("Produto não disponível");
        }

        ItemCarrinho itemCart = itemCartRepository
                .searchItemOnCart(cart.getId(), prodId)
                .orElse(null);

        if(itemCart !=null){
            Integer quantitySum = itemCart.getQuantity() + quantity;
            produtoService.validateQuantity(quantitySum, prod.getMaxLimit());
            itemCart.setQuantity(quantitySum);
            itemCartRepository.save(itemCart);
        }else {
            ItemCarrinho  newItem = new ItemCarrinho();
            newItem.setCart(cart);
            newItem.setProduct(prod);
            newItem.setQuantity(quantity);
            newItem.setUnitPrice(prod.getPrice());
            cart.getItems().add(newItem);
            cartRepository.save(cart);
        }

        return getCartByKeycloakUserId(keycloakId);
    }

    @Transactional
    public Carrinho removeItemFromCart(Long userId, Long itemId){
        itemCartRepository.deleteById(itemId);
        return getCartByUserId(userId);
    }

    @Transactional
    public Carrinho removeItemFromCart(String keycloakId, Long productId) {
        Carrinho carrinho = getCartByKeycloakUserId(keycloakId);
        itemCartRepository.deleteByCartIdAndProductId(carrinho.getId(), productId);
        return getCartByKeycloakUserId(keycloakId);
    }

    @Transactional
    public Carrinho updateItemQuantity(String keycloakId, Long itemId, Integer newQuantity) {
        Carrinho cart = getCartByKeycloakUserId(keycloakId);

        ItemCarrinho item = cart.getItems().stream()
                .filter(i -> i.getId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Item não encontrado no carrinho"));

        produtoService.validateQuantity(newQuantity, item.getProduct().getMaxLimit());

        item.setQuantity(newQuantity);
        itemCartRepository.save(item);

        return getCartByKeycloakUserId(keycloakId);
    }

    @Transactional
    public Carrinho addOneItem(Long usuarioId, Long itemId){
        Carrinho cart = getCartByUserId(usuarioId);

        ItemCarrinho item = cart.getItems().stream()
                .filter(i -> i.getId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Item não encontrado no carrinho"));

        Integer newQuantity = item.getQuantity() + 1;
        produtoService.validateQuantity(newQuantity, item.getProduct().getMaxLimit());

        item.setQuantity(newQuantity);
        itemCartRepository.save(item);

        return getCartByUserId(usuarioId);
    }

    @Transactional
    public Carrinho subtractOneItem(Long usuarioId, Long itemId){
        Carrinho cart = getCartByUserId(usuarioId);

        ItemCarrinho item = cart.getItems().stream()
                .filter(i -> i.getId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Item não encontrado no carrinho"));

        Integer newQuantity = item.getQuantity() - 1;
        produtoService.validateQuantity(newQuantity, item.getProduct().getMaxLimit());

        item.setQuantity(newQuantity);
        itemCartRepository.save(item);

        return getCartByUserId(usuarioId);
    }

    public BigDecimal calcTotal(String keycloakId) {
        Carrinho carrinho = getCartByKeycloakUserId(keycloakId);
        return carrinho.getItems().stream()
                .map(item -> item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public Integer calcTotalItens(String keycloakId){
        Carrinho cart = getCartByKeycloakUserId(keycloakId);
        return cart.getItems().stream()
                .mapToInt(ItemCarrinho::getQuantity)
                .sum();
    }

    @Transactional
    public void clearCart(String keycloakId) {
        Carrinho cart = getCartByKeycloakUserId(keycloakId);
        cart.getItems().clear();
        cartRepository.save(cart);
    }
}
