package com.felype.Agendix.model;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade que representa o usuário do sistema.
 * Um usuário pode criar reservas em salas disponíveis.
 */
@Entity
@Table(name = "usuarios")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, length = 100)
    private String nome;

    @Column(nullable = false, unique = true, length = 120)
    private String email;

    protected Usuario() {
        // Construtor protegido exigido pelo JPA
    }

    public Usuario(String nome, String email) {
        this.nome = Objects.requireNonNull(nome, "O nome é obrigatório.");
        this.email = Objects.requireNonNull(email, "O e-mail é obrigatório.");
    }

    public Usuario(Integer id, String nome, String email) {
    }

    // ===== Getters =====
    public Integer getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getEmail() {
        return email;
    }

    @Override
    public String toString() {
        return nome + " <" + email + ">";
    }
}

