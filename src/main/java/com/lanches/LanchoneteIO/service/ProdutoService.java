package com.lanches.LanchoneteIO.service;

import com.lanches.LanchoneteIO.model.Produto;
import com.lanches.LanchoneteIO.repository.ProdutoRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class ProdutoService {
    @Autowired
    ProdutoRepository prodRepo;

    public Produto createProduct(Produto prod) {
        if (prod.getPrice().compareTo(BigDecimal.ONE.ZERO) <= 0) {
            throw new RuntimeException("Preço deve ser maior que zero");
        }
        if (prod.getMaxLimit() <= 0) {
            throw new RuntimeException("Limite máximo deve ser maior que zero");
        }
        return prodRepo.save(prod);
    }

    public Produto getProductById(Long id){
        return prodRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Produto não encontrado"));
    }

    public List<Produto> listAllProducts() {
        return prodRepo.findAll();
    }

    public List<Produto> listAllAvailable() {
        return prodRepo.listAvailableOrdered();
    }

    public List<Produto> searchByName(String nome) {
        return prodRepo.findByNameContainingIgnoreCase(nome);
    }

    @Transactional
    public Produto atualizarProduto(Long id, Produto updatedProd) {
        Produto prod = getProductById(id);

        if (updatedProd.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("Preço deve ser maior que zero");
        }
        if (updatedProd.getMaxLimit() <= 0) {
            throw new RuntimeException("Limite máximo deve ser maior que zero");
        }

        prod.setName(updatedProd.getName());
        prod.setDescription(updatedProd.getDescription());
        prod.setPrice(updatedProd.getPrice());
        prod.setMaxLimit(updatedProd.getMaxLimit());
        prod.setAvailable(updatedProd.getAvailable());
        return prodRepo.save(prod);
    }

    @Transactional
    public void deleteProduct(Long id) {
        prodRepo.deleteById(id);
    }

    public void validateQuantity(Integer quantity, Integer maxLimit) {
        if (quantity == null || quantity <= 0) {
            throw new RuntimeException("Quantidade deve ser maior que zero");
        }
        if (quantity > maxLimit) {
            throw new RuntimeException("Quantidade excede o limite máximo de " + maxLimit);
        }
    }
}
