
package com.felype.Agendix.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record SalaDTO(

        Integer id,

        @NotBlank(message = "O nome da sala é obrigatório.")
        @Size(
            max = 100,
            message = "O nome deve possuir no máximo 100 caracteres."
        )
        String nome,

        @Positive(message = "A capacidade deve ser positiva.")
        int capacidade,

        boolean ativa

) {}
