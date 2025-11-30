package com.lanches.LanchoneteIO.service;

import com.lanches.LanchoneteIO.model.*;
import com.lanches.LanchoneteIO.repository.ItemReciboRepository;
import com.lanches.LanchoneteIO.repository.ReciboRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public class ReciboService {
    @Autowired
    private ReciboRepository reciboRepository;

    @Autowired
    private CarrinhoService carrinhoService;

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private ItemReciboRepository itemReciboRepository;

    @Transactional
    public Recibo cartCheckout(Long usuarioId) {
        Carrinho cart = carrinhoService.getCartByUserId(usuarioId);

        if (cart.getItems().isEmpty()) {
            throw new RuntimeException("Carrinho vazio, não é possível finalizar a compra");
        }

        Usuario usuario = usuarioService.getUserById(usuarioId);

        Recibo receipt = new Recibo();
        receipt.setUser(usuario);
        receipt.setStatus(ReciboStatus.PENDENTE);

        BigDecimal totalValue = BigDecimal.ZERO;

        for (ItemCarrinho itemCarrinho : cart.getItems()) {
            ItemRecibo itemReceipt = new ItemRecibo();
            itemReceipt.setReceipt(receipt);
            itemReceipt.setProduct(itemCarrinho.getProduct());
            itemReceipt.setQuantity(itemCarrinho.getQuantity());
            itemReceipt.setUnitPrice(itemCarrinho.getUnitPrice());

            receipt.getItens().add(itemReceipt);
            totalValue = totalValue.add(itemReceipt.getUnitPrice()
                    .multiply(BigDecimal.valueOf(itemReceipt.getQuantity())));
        }

        receipt.setTotalValue(totalValue);
        Recibo newReceipt = reciboRepository.save(receipt);

        carrinhoService.clearCart(usuarioId);

        return newReceipt;
    }

    public Recibo getById(Long id) {
        return reciboRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Recibo não encontrado"));
    }

    public List<Recibo> listReceiptByUser(Long userId) {
        return reciboRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    public List<Recibo> listAll() {
        return reciboRepository.findAll();
    }

    public List<Recibo> listByStatus(ReciboStatus status) {
        return reciboRepository.findByStatus(status);
    }

    @Transactional
    public Recibo updateStatus(Long id, ReciboStatus newStatus) {
        Recibo receipt = getById(id);
        receipt.setStatus(newStatus);
        return reciboRepository.save(receipt);
    }

    public BigDecimal calcTotalReceipt(Long recieiptId) {
        Recibo recibo = getById(recieiptId);
        return recibo.getItens().stream()
                .map(item -> item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
