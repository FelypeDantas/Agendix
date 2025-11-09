package com.felype.Agendix.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Entidade que representa uma reserva feita por um usuário em uma sala específica.
 * Contém validações de domínio e política clara de conflito e cancelamento.
 */
@Entity
@Table(name = "reservas")
public class Reserva {

    public enum Status {
        ATIVA, CANCELADA
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    // Relacionamento: muitas reservas pertencem a uma sala
    @ManyToOne(optional = false)
    @JoinColumn(name = "sala_id")
    private Sala sala;

    // Relacionamento: muitas reservas pertencem a um usuário
    @ManyToOne(optional = false)
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    @Column(nullable = false)
    private LocalDateTime inicio;

    @Column(nullable = false)
    private LocalDateTime fim;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Status status;

    protected Reserva() {
        // Construtor protegido exigido pelo JPA
    }

    public Reserva(Sala sala, Usuario usuario, LocalDateTime inicio, LocalDateTime fim) {
        this.sala = Objects.requireNonNull(sala, "A sala é obrigatória.");
        this.usuario = Objects.requireNonNull(usuario, "O usuário é obrigatório.");
        this.inicio = Objects.requireNonNull(inicio, "A data de início é obrigatória.");
        this.fim = Objects.requireNonNull(fim, "A data de fim é obrigatória.");

        validarDominio();
        this.status = Status.ATIVA;
    }

    // ===== Validações de domínio =====
    private void validarDominio() {
        if (!sala.isAtiva()) {
            throw new IllegalStateException("Não é possível reservar uma sala inativa.");
        }

        if (!inicio.isBefore(fim)) {
            throw new IllegalArgumentException("A data de início deve ser anterior à data de fim.");
        }
    }

    // ===== Política de conflito =====
    /**
     * Verifica se esta reserva conflita com outra na mesma sala.
     * Intervalo semiaberto: [início, fim)
     * - Fim == início → permitido
     * - Início < fim → conflito
     */
    public boolean conflitaCom(Reserva outra) {
        if (this.status == Status.CANCELADA || outra.status == Status.CANCELADA) {
            return false; // Reservas canceladas não participam de conflito
        }

        if (!this.sala.getId().equals(outra.sala.getId())) {
            return false; // Salas diferentes não conflitam
        }

        boolean sobrepoe = this.inicio.isBefore(outra.fim) && outra.inicio.isBefore(this.fim);
        return sobrepoe;
    }

    // ===== Regras de estado =====
    public void cancelar() {
        if (this.status == Status.CANCELADA) {
            throw new IllegalStateException("A reserva já está cancelada.");
        }
        this.status = Status.CANCELADA;
    }

    public boolean estaAtiva() {
        return this.status == Status.ATIVA;
    }

    // ===== Getters =====
    public Integer getId() {
        return id;
    }

    public Sala getSala() {
        return sala;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public LocalDateTime getInicio() {
        return inicio;
    }

    public LocalDateTime getFim() {
        return fim;
    }

    public Status getStatus() {
        return status;
    }

    @Override
    public String toString() {
        return String.format("Reserva #%d [%s - %s] %s (%s)",
                id, inicio, fim, sala.getNome(), status);
    }
}