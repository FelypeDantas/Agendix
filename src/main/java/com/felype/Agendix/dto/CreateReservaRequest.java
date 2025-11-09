package com.felype.Agendix.dto;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

/**
 * Request para criar reserva. Mantemos ids de sala e usuário aqui para simplicidade.
 */
public record CreateReservaRequest(
        @NotNull(message = "salaId é obrigatório") Integer salaId,
        @NotNull(message = "usuarioId é obrigatório") Integer usuarioId,
        @NotNull(message = "inicio é obrigatório") LocalDateTime inicio,
        @NotNull(message = "fim é obrigatório") LocalDateTime fim
) {}
