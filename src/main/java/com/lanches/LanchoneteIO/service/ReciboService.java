package com.lanches.LanchoneteIO.service;

import com.lanches.LanchoneteIO.dto.ItemReciboDTO;
import com.lanches.LanchoneteIO.dto.ProdutoDTO;
import com.lanches.LanchoneteIO.dto.ReciboDTO;
import com.lanches.LanchoneteIO.model.*;
import com.lanches.LanchoneteIO.repository.ItemReciboRepository;
import com.lanches.LanchoneteIO.repository.ReciboRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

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
    public Recibo cartCheckout(String keycloakId) {
        Carrinho cart = carrinhoService.getCartByKeycloakUserId(keycloakId);

        if (cart.getItems().isEmpty()) {
            throw new RuntimeException("Carrinho vazio, não é possível finalizar a compra");
        }

        Usuario usuario = usuarioService.getUserByKeycloakId(keycloakId);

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

        carrinhoService.clearCart(keycloakId);

        return newReceipt;
    }

    public List<ReciboDTO> listMe(String keycloakId){
        List<Recibo> recibos = reciboRepository.findByUserKeycloakIdOrderByCreatedAtDesc(keycloakId);
        List<ReciboDTO> dtos = recibos.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());

        return dtos;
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

    public ReciboDTO statusToConf(Long id){
        Recibo rec = reciboRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Recibo não encontrado"));

        if(rec.getStatus() != ReciboStatus.PENDENTE){
            throw new RuntimeException("Apenas recibos PENDENTES podem ser confirmados. Status atual: " + rec.getStatus());
        }

        rec.setStatus(ReciboStatus.CONFIRMADO);
        Recibo updatedRecibo = reciboRepository.save(rec);

        return convertToDTO(updatedRecibo);
    }

    public ReciboDTO statusToPrep(Long id){
        Recibo rec = reciboRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Recibo não encontrado"));

        if(rec.getStatus() != ReciboStatus.CONFIRMADO){
            throw new RuntimeException("Apenas recibos CONFIRMADOS podem ser preparados. Status atual: " + rec.getStatus());
        }

        rec.setStatus(ReciboStatus.PREPARANDO);
        Recibo updatedRecibo = reciboRepository.save(rec);

        return convertToDTO(updatedRecibo);
    }

    public ReciboDTO statusToPro(Long id){
        Recibo rec = reciboRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Recibo não encontrado"));

        if(rec.getStatus() != ReciboStatus.PREPARANDO){
            throw new RuntimeException("Apenas recibos EM PREPARADO podem ser prontos. Status atual: " + rec.getStatus());
        }

        rec.setStatus(ReciboStatus.PRONTO);
        Recibo updatedRecibo = reciboRepository.save(rec);

        return convertToDTO(updatedRecibo);
    }

    public ReciboDTO statusToEnt(Long id, String keycloakId){
        Recibo rec = reciboRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Recibo não encontrado"));

        if(rec.getStatus() != ReciboStatus.PRONTO)
            throw new RuntimeException("Apenas recibos PRONTOS podem ser entregues. Status atual: " + rec.getStatus());


        if(rec.getUser().getKeycloakId() != keycloakId)
            throw new RuntimeException("Você não pode cancelar um pedido que não te pertence. Status atual: " + rec.getStatus());

        rec.setStatus(ReciboStatus.ENTREGUE);
        Recibo updatedRecibo = reciboRepository.save(rec);

        return convertToDTO(updatedRecibo);
    }

    public ReciboDTO statusToCan(Long id){
        Recibo rec = reciboRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Recibo não encontrado"));

        if(rec.getStatus() == ReciboStatus.ENTREGUE){
            throw new RuntimeException("Recibos confirmados como ENTREGUES não podem ser cancelados. Status atual: " + rec.getStatus());
        }

        rec.setStatus(ReciboStatus.CANCELADO);
        Recibo updatedRecibo = reciboRepository.save(rec);

        return convertToDTO(updatedRecibo);
    }

    public ReciboDTO convertToDTO(Recibo recibo) {
        ReciboDTO dto = new ReciboDTO();
        dto.setId(recibo.getId());

        if (recibo.getUser() != null) {
            dto.setUserId(recibo.getUser().getId());
            dto.setUserName(recibo.getUser().getName());
        }

        if (recibo.getItens() != null) {
            List<ItemReciboDTO> itemDtos = recibo.getItens().stream()
                    .map(this::convertItemToDTO)
                    .collect(Collectors.toList());
            dto.setItems(itemDtos);
        }

        dto.setTotalValue(recibo.getTotalValue());
        dto.setStatus(String.valueOf(recibo.getStatus()));
        dto.setCreatedAt(recibo.getCreatedAt());
        dto.setUpdatedAt(recibo.getUpdatedAt());

        return dto;
    }

    private ItemReciboDTO convertItemToDTO(ItemRecibo item) {
        ItemReciboDTO dto = new ItemReciboDTO();
        dto.setId(item.getId());
        dto.setQuantity(item.getQuantity());
        dto.setUnitPrice(item.getUnitPrice());


        if (item.getProduct() != null) {
            dto.setProductId(item.getProduct().getId());
            dto.setProductName(item.getProduct().getName());
            dto.setSubtotal(item.getSubtotal());
        }

        return dto;
    }
}
