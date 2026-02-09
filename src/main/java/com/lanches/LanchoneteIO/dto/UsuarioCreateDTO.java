package com.lanches.LanchoneteIO.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UsuarioCreateDTO {
    @NotBlank(message = "Nome de usuário deve ser preenchido")
    private String name;

    @NotBlank(message = "Email de usuário deve ser preenchido")
    @Email(message = "Email Inválido")
    private String email;

    @NotBlank(message = "Telefone é obrigatório")
    @Pattern(
            regexp = "^\\(\\d{2}\\) \\d \\d{4}-\\d{4}$",
            message = "Telefone deve seguir o padrão (dd) x xxxx-xxxx"
    )
    private String phoneNumber;
    @NotBlank(message = "Endereço é obrigatório")
    private String address;

    @NotBlank(message = "Deve ter uma senha")
    @NotNull(message = "deve ter uma senha")
    private String password;
}
