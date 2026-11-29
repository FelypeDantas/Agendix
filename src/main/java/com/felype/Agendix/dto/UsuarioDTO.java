
package com.felype.Agendix.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UsuarioDTO(

        Integer id,

        @NotBlank(message = "O nome é obrigatório.")
        @Size(
            max = 100,
            message = "O nome deve possuir no máximo 100 caracteres."
        )
        String nome,

        @NotBlank(message = "O e-mail é obrigatório.")
        @Email(message = "Informe um e-mail válido.")
        @Size(
            max = 120,
            message = "O e-mail deve possuir no máximo 120 caracteres."
        )
        String email

) {}
