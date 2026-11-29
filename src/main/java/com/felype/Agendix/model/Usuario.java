
package com.felype.Agendix.model;

import jakarta.persistence.*;

import java.util.Objects;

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

    // Construtor protegido exigido pelo JPA
    protected Usuario() {
    }

    // Construtor para criação de usuários
    public Usuario(String nome, String email) {
        setNome(nome);
        setEmail(email);
    }

    // Construtor com ID, útil em situações específicas
    public Usuario(Integer id, String nome, String email) {
        this.id = id;
        setNome(nome);
        setEmail(email);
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

    // ===== Setters =====

    public void setNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException(
                "O nome é obrigatório."
            );
        }

        if (nome.trim().length() > 100) {
            throw new IllegalArgumentException(
                "O nome deve possuir no máximo 100 caracteres."
            );
        }

        this.nome = nome.trim();
    }

    public void setEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException(
                "O e-mail é obrigatório."
            );
        }

        if (email.trim().length() > 120) {
            throw new IllegalArgumentException(
                "O e-mail deve possuir no máximo 120 caracteres."
            );
        }

        this.email = email.trim().toLowerCase();
    }

    @Override
    public String toString() {
        return nome + " <" + email + ">";
    }
}
