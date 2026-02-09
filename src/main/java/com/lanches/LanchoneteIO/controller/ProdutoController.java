package com.lanches.LanchoneteIO.controller;

import com.lanches.LanchoneteIO.dto.ProdutoCreateDTO;
import com.lanches.LanchoneteIO.dto.ProdutoDTO;
import com.lanches.LanchoneteIO.model.Produto;
import com.lanches.LanchoneteIO.service.ProdutoService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/produtos")
public class ProdutoController {

    @Autowired
    private ProdutoService prodService;

    @PostMapping("/funcionario")
    public ResponseEntity<ProdutoDTO> createProduct(@Valid @RequestBody ProdutoCreateDTO produtoCreateDTO) {
        Produto produto = new Produto();
        produto.setName(produtoCreateDTO.getName());
        produto.setDescription(produtoCreateDTO.getDescription());
        produto.setPrice(produtoCreateDTO.getPrice());
        produto.setMaxLimit(produtoCreateDTO.getMaxLimit());

        Produto produtoCriado = prodService.createProduct(produto);
        return ResponseEntity.status(HttpStatus.CREATED).body(convertToDTO(produtoCriado));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProdutoDTO> getProduct(@PathVariable Long id) {
        Produto prod = prodService.getProductById(id);
        return ResponseEntity.ok(convertToDTO(prod));
    }

    @GetMapping
    public ResponseEntity<List<ProdutoDTO>> listAllProducts() {
        List<Produto> prods = prodService.listAllProducts();
        List<ProdutoDTO> dtos = prods.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/disponiveis")
    public ResponseEntity<List<ProdutoDTO>> listAllAvailable() {
        List<Produto> prods = prodService.listAllAvailable();
        List<ProdutoDTO> dtos = prods.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/buscar")
    public ResponseEntity<List<ProdutoDTO>> searchByName(@RequestParam String name) {
        List<Produto> prods = prodService.searchByName(name);
        List<ProdutoDTO> dtos = prods.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @PutMapping("/funcionario/{id}")
    public ResponseEntity<ProdutoDTO> atualizarProduto(@PathVariable Long id,
                                                       @Valid @RequestBody ProdutoCreateDTO produtoCreateDTO) {
        Produto updatedProd = new Produto();
        updatedProd.setName(produtoCreateDTO.getName());
        updatedProd.setDescription(produtoCreateDTO.getDescription());
        updatedProd.setPrice(produtoCreateDTO.getPrice());
        updatedProd.setMaxLimit(produtoCreateDTO.getMaxLimit());
        updatedProd.setAvailable(produtoCreateDTO.getAvailable());

        Produto produto = prodService.updateProduct(id, updatedProd);
        return ResponseEntity.ok(convertToDTO(produto));
    }

    @DeleteMapping("/funcionario/{id}")
    public ResponseEntity<Void> deletarProduto(@PathVariable Long id) {
        prodService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }

    private ProdutoDTO convertToDTO(Produto prod) {
        ProdutoDTO dto = new ProdutoDTO();
        dto.setId(prod.getId());
        dto.setName(prod.getName());
        dto.setDescription(prod.getDescription());
        dto.setPrice(prod.getPrice());
        dto.setMaxLimit(prod.getMaxLimit());
        dto.setAvailable(prod.getAvailable());
        dto.setCreatedAt(prod.getCreatedAt());
        return dto;
    }
}

