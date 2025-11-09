package com.felype.Agendix.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public record SalaDTO(
        Integer id,
        @NotBlank(message = "nome é obrigatório") String nome,
        @Positive(message = "capacidade deve ser positiva") int capacidade,
        Boolean ativa
) {
    @Override
    public Integer id() {
        return id;
    }

    @Override
    public String nome() {
        return nome;
    }

    @Override
    public int capacidade() {
        return capacidade;
    }

    @Override
    public Boolean ativa() {
        return ativa;
    }
}
