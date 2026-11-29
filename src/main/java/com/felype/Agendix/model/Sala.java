
package com.felype.Agendix.model;

import jakarta.persistence.*;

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

    // Construtor protegido exigido pelo JPA
    protected Sala() {
    }

    // Construtor para criação
    public Sala(String nome, int capacidade, boolean ativa) {
        setNome(nome);
        setCapacidade(capacidade);
        this.ativa = ativa;
    }

    // Construtor com ID
    public Sala(Integer id, String nome, int capacidade, boolean ativa) {
        this.id = id;
        setNome(nome);
        setCapacidade(capacidade);
        this.ativa = ativa;
    }

    // ===== Regras de domínio =====

    public void ativar() {
        this.ativa = true;
    }

    public void desativar() {
        this.ativa = false;
    }

    public void atualizarNome(String nome) {
        setNome(nome);
    }

    public void atualizarCapacidade(int capacidade) {
        setCapacidade(capacidade);
    }

    private void setNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException(
                "O nome da sala é obrigatório."
            );
        }

        if (nome.trim().length() > 100) {
            throw new IllegalArgumentException(
                "O nome da sala deve possuir no máximo 100 caracteres."
            );
        }

        this.nome = nome.trim();
    }

    private void setCapacidade(int capacidade) {
        if (capacidade <= 0) {
            throw new IllegalArgumentException(
                "A capacidade deve ser positiva."
            );
        }

        this.capacidade = capacidade;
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
