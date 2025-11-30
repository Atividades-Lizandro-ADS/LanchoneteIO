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

    @Transactional
    public Carrinho addItem(Long userId, Long prodId, Integer quantity){
        Carrinho cart = getCartByUserId(userId);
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

        return getCartByUserId(userId);
    }

    @Transactional
    public Carrinho removeItemFromCart(Long userId, Long itemId){
        itemCartRepository.deleteById(itemId);
        return getCartByUserId(userId);
    }

    @Transactional
    public Carrinho atualizarQuantidadeItem(Long usuarioId, Long itemId, Integer newQuantity) {
        Carrinho cart = getCartByUserId(usuarioId);

        ItemCarrinho item = cart.getItems().stream()
                .filter(i -> i.getId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Item não encontrado no carrinho"));

        produtoService.validateQuantity(newQuantity, item.getProduct().getMaxLimit());

        item.setQuantity(newQuantity);
        itemCartRepository.save(item);

        return getCartByUserId(usuarioId);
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

    public BigDecimal calcTotal(Long userId) {
        Carrinho carrinho = getCartByUserId(userId);
        return carrinho.getItems().stream()
                .map(item -> item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public Integer calcTotalItens(Long userId){
        Carrinho cart = getCartByUserId(userId);
        return cart.getItems().stream()
                .mapToInt(ItemCarrinho::getQuantity)
                .sum();
    }

    @Transactional
    public void clearCart(Long userId) {
        Carrinho cart = getCartByUserId(userId);
        cart.getItems().forEach(item -> itemCartRepository.deleteById(item.getId()));
    }
}
