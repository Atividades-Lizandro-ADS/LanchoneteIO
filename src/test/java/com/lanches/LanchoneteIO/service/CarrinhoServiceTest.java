package com.lanches.LanchoneteIO.service;

import com.lanches.LanchoneteIO.model.Carrinho;
import com.lanches.LanchoneteIO.model.ItemCarrinho;
import com.lanches.LanchoneteIO.model.Produto;
import com.lanches.LanchoneteIO.model.Usuario;
import com.lanches.LanchoneteIO.repository.CarrinhoRepository;
import com.lanches.LanchoneteIO.repository.ItemCarrinhoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ActiveProfiles("test")
@DisplayName("Testes do CarrinhoService")
public class CarrinhoServiceTest {

    @Mock
    private CarrinhoRepository carrinhoRepository;

    @Mock
    private ProdutoService produtoService;

    @Mock
    private ItemCarrinhoRepository itemCarrinhoRepository;

    @InjectMocks
    private CarrinhoService carrinhoService;

    private Usuario usuario;
    private Carrinho carrinho;
    private Produto produto;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        usuario = new Usuario();
        usuario.setId(1L);
        usuario.setName("João");
        usuario.setEmail("joao@email.com");

        carrinho = new Carrinho();
        carrinho.setId(1L);
        carrinho.setUser(usuario);

        produto = new Produto();
        produto.setId(1L);
        produto.setName("Pastel");
        produto.setPrice(BigDecimal.valueOf(12.50));
        produto.setMaxLimit(5);
        produto.setAvailable(true);
    }


    @Test
    @DisplayName("Deve lançar erro quando quantidade for zero")
    void testAddItemWithQuantityZero() {
        when(carrinhoRepository.findByUserId(1L)).thenReturn(Optional.of(carrinho));
        when(produtoService.getProductById(1L)).thenReturn(produto);
        doThrow(new RuntimeException("Quantidade deve ser maior que zero"))
                .when(produtoService).validateQuantity(0, 5);

        assertThrows(RuntimeException.class, () -> {
            carrinhoService.addItem(1L, 1L, 0);
        });
    }

    @Test
    @DisplayName("Deve lançar erro quando quantidade exceder limite máximo")
    void testAddItemAboveMaxCapacity() {
        when(carrinhoRepository.findByUserId(1L)).thenReturn(Optional.of(carrinho));
        when(produtoService.getProductById(1L)).thenReturn(produto);
        doThrow(new RuntimeException("Quantidade excede o limite máximo de 5"))
                .when(produtoService).validateQuantity(10, 5);

        assertThrows(RuntimeException.class, () -> {
            carrinhoService.addItem(1L, 1L, 10);
        });
    }


    @Test
    @DisplayName("Deve lançar erro quando tentar adicionar produto indisponível")
    void testAddItemWithUnavailableProduct() {
        produto.setAvailable(false);

        when(carrinhoRepository.findByUserId(1L)).thenReturn(Optional.of(carrinho));
        when(produtoService.getProductById(1L)).thenReturn(produto);

        assertThrows(RuntimeException.class, () -> {
            carrinhoService.addItem(1L, 1L, 2);
        });
    }


    @Test
    @DisplayName("Deve adicionar novo item ao carrinho com sucesso")
    void testAddItemwithSucess() {
        when(carrinhoRepository.findByUserId(1L)).thenReturn(Optional.of(carrinho));
        when(produtoService.getProductById(1L)).thenReturn(produto);
        when(itemCarrinhoRepository.searchItemOnCart(1L, 1L)).thenReturn(Optional.empty());
        when(carrinhoRepository.save(any(Carrinho.class))).thenReturn(carrinho);

        Carrinho resultado = carrinhoService.addItem(1L, 1L, 2);

        assertNotNull(resultado);
        verify(carrinhoRepository, times(2)).findByUserId(1L);
    }

    @Test
    @DisplayName("Deve somar quantidade quando item já existe no carrinho")
    void testAddItemJaExistenteNoCarrinho() {
        ItemCarrinho itemExistente = new ItemCarrinho();
        itemExistente.setId(1L);
        itemExistente.setQuantity(2);
        itemExistente.setProduct(produto);

        when(carrinhoRepository.findByUserId(1L)).thenReturn(Optional.of(carrinho));
        when(produtoService.getProductById(1L)).thenReturn(produto);
        when(itemCarrinhoRepository.searchItemOnCart(1L, 1L))
                .thenReturn(Optional.of(itemExistente));
        when(carrinhoRepository.findByUserId(1L)).thenReturn(Optional.of(carrinho));

        carrinhoService.addItem(1L, 1L, 3);

        assertEquals(5, itemExistente.getQuantity());
        verify(itemCarrinhoRepository).save(itemExistente);
    }

    @Test
    @DisplayName("Deve lançar erro ao somar quantidade que excede limite")
    void testAddItemComSomaQueExcedeLimite() {
        ItemCarrinho itemExistente = new ItemCarrinho();
        itemExistente.setId(1L);
        itemExistente.setQuantity(4);
        itemExistente.setProduct(produto);

        when(carrinhoRepository.findByUserId(1L)).thenReturn(Optional.of(carrinho));
        when(produtoService.getProductById(1L)).thenReturn(produto);
        when(itemCarrinhoRepository.searchItemOnCart(1L, 1L))
                .thenReturn(Optional.of(itemExistente));
        doThrow(new RuntimeException("Quantidade excede o limite máximo de 5"))
                .when(produtoService).validateQuantity(9, 5);

        assertThrows(RuntimeException.class, () -> {
            carrinhoService.addItem(1L, 1L, 5);
        });
    }

    @Test
    @DisplayName("Deve calcular total correto do carrinho")
    void testCalcularTotalDoCarrinho() {
        ItemCarrinho item1 = new ItemCarrinho();
        item1.setUnitPrice(BigDecimal.valueOf(12.50));
        item1.setQuantity(2);

        ItemCarrinho item2 = new ItemCarrinho();
        item2.setUnitPrice(BigDecimal.valueOf(8.00));
        item2.setQuantity(3);

        carrinho.getItems().add(item1);
        carrinho.getItems().add(item2);

        when(carrinhoRepository.findByUserId(1L)).thenReturn(Optional.of(carrinho));

        BigDecimal total = carrinhoService.calcTotal(1L);

        assertEquals(BigDecimal.valueOf(49.00), total);
    }

    @Test
    @DisplayName("Deve contar total de itens do carrinho corretamente")
    void testContarTotalItens() {
        ItemCarrinho item1 = new ItemCarrinho();
        item1.setQuantity(2);

        ItemCarrinho item2 = new ItemCarrinho();
        item2.setQuantity(3);

        carrinho.getItems().add(item1);
        carrinho.getItems().add(item2);

        when(carrinhoRepository.findByUserId(1L)).thenReturn(Optional.of(carrinho));

        Integer total = carrinhoService.calcTotalItens(1L);

        // 2 + 3 = 5
        assertEquals(5, total);
    }

    @Test
    @DisplayName("Deve retornar 0 quando carrinho vazio")
    void testTotalCarrinhoVazio() {
        when(carrinhoRepository.findByUserId(1L)).thenReturn(Optional.of(carrinho));

        BigDecimal total = carrinhoService.calcTotal(1L);

        assertEquals(BigDecimal.ZERO, total);
    }
}

