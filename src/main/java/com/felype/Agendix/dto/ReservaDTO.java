package com.felype.Agendix.dto;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public record ReservaCadastroDTO(

        @NotNull(message = "A sala é obrigatória.")
        Integer salaId,

        @NotNull(message = "O usuário é obrigatório.")
        Integer usuarioId,

        @NotNull(message = "A data de início é obrigatória.")
        LocalDateTime inicio,

        @NotNull(message = "A data de término é obrigatória.")
        LocalDateTime fim

) {}
