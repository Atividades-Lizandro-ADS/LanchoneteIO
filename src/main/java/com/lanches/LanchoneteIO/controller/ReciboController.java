package com.lanches.LanchoneteIO.controller;

import com.lanches.LanchoneteIO.dto.ReciboDTO;
import com.lanches.LanchoneteIO.model.Recibo;
import com.lanches.LanchoneteIO.service.ReciboService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/recibo")
public class ReciboController {
    @Autowired
    ReciboService reciboService;

    @GetMapping
    public ResponseEntity<List<ReciboDTO>> meusPedidos(@AuthenticationPrincipal Jwt jwt){
        String keycloakId = jwt.getSubject();
        List<ReciboDTO> pedidos = reciboService.listMe(keycloakId);
        return ResponseEntity.ok(pedidos);

    }

    @PostMapping("/checkout")
    public ResponseEntity<ReciboDTO> checkout(@AuthenticationPrincipal Jwt jwt) {
        String keycloakId = jwt.getSubject();
        Recibo recibo = reciboService.cartCheckout(keycloakId);
        return ResponseEntity.status(HttpStatus.CREATED).body(reciboService.convertToDTO(recibo));
    }

    @PatchMapping("/funcionarios/{id}/conf")
    public ResponseEntity<ReciboDTO> reciboStatusConf(@PathVariable Long id){
        ReciboDTO recibo = reciboService.statusToConf(id);

        return ResponseEntity.ok(recibo);
    }

    @PatchMapping("/funcionarios/{id}/prep")
    public ResponseEntity<ReciboDTO> reciboStatusPrep(@PathVariable Long id){
        ReciboDTO recibo = reciboService.statusToPrep(id);

        return ResponseEntity.ok(recibo);
    }

    @PatchMapping("/funcionarios/{id}/pro")
    public ResponseEntity<ReciboDTO> reciboStatusPro(@PathVariable Long id){
        ReciboDTO recibo = reciboService.statusToPro(id);

        return ResponseEntity.ok(recibo);
    }

    @PatchMapping("/{id}/entregue")
    public ResponseEntity<ReciboDTO> reciboStatusEnt(@PathVariable Long id,
                                                     @AuthenticationPrincipal Jwt jwt){
        String keycloakId = jwt.getSubject();
        ReciboDTO recibo = reciboService.statusToEnt(id, keycloakId);

        return ResponseEntity.ok(recibo);
    }

    @PatchMapping("/{id}/cancelar")
    public ResponseEntity<ReciboDTO> reciboStatusCan(@PathVariable Long id){
        ReciboDTO recibo = reciboService.statusToCan(id);

        return ResponseEntity.ok(recibo);
    }
}
