package com.lanches.LanchoneteIO.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UsuarioCreateDTO {
    private String name;
    private String email;
    private String phoneNumber;
    private String address;
}
