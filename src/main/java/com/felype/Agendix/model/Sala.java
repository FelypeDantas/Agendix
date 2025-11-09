package com.felype.Agendix.model;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade que representa uma sala de reunião ou espaço físico.
 * Contém atributos essenciais e validações de domínio para garantir consistence.
 */
@Entity
@Table(name = "salas")
public class Sala {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, length = 100)
    private String nome;

    @Column(nullable = false)
    private int capacidade;

    @Column(nullable = false)
    private boolean ativa;

    protected Sala() {
        // Construtor protegido exigido pelo JPA
    }

    public Sala(String nome, int capacidade, boolean ativa) {
        if (capacidade <= 0) {
            throw new IllegalArgumentException("A capacidade deve ser positiva.");
        }
        this.nome = Objects.requireNonNull(nome, "O nome da sala é obrigatório.");
        this.capacidade = capacidade;
        this.ativa = ativa;
    }

    public Sala(Integer id, String nome, int capacidade, boolean ativa) {
    }

    // ===== Re-gras de domínio =====
    public void desativar() {
        this.ativa = false;
    }

    public void ativar() {
        this.ativa = true;
    }

    // ===== Getters =====
    public Integer getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public int getCapacidade() {
        return capacidade;
    }

    public boolean isAtiva() {
        return ativa;
    }

    @Override
    public String toString() {
        return nome + " (capacidade: " + capacidade + ")";
    }
}
