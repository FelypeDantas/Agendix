
package com.felype.Agendix.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(
    name = "reservas",
    indexes = {
        @Index(
            name = "idx_reserva_conflito",
            columnList = "sala_id, status, inicio, fim"
        )
    }
)
public class Reserva {

    public enum Status {
        ATIVA,
        CANCELADA
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    // Muitas reservas podem pertencer a uma sala
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "sala_id", nullable = false)
    private Sala sala;

    // Muitas reservas podem pertencer a um usuário
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Column(nullable = false)
    private LocalDateTime inicio;

    @Column(nullable = false)
    private LocalDateTime fim;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Status status;

    // Construtor exigido pelo JPA
    protected Reserva() {
    }

    // Construtor para criação de reservas
    public Reserva(
            Sala sala,
            Usuario usuario,
            LocalDateTime inicio,
            LocalDateTime fim
    ) {
        this.sala = Objects.requireNonNull(
            sala, "A sala é obrigatória."
        );

        this.usuario = Objects.requireNonNull(
            usuario, "O usuário é obrigatório."
        );

        this.inicio = Objects.requireNonNull(
            inicio, "A data de início é obrigatória."
        );

        this.fim = Objects.requireNonNull(
            fim, "A data de fim é obrigatória."
        );

        validarDominio();

        this.status = Status.ATIVA;
    }

    // ===== Validações de domínio =====

    private void validarDominio() {

        if (!sala.isAtiva()) {
            throw new IllegalStateException(
                "Não é possível reservar uma sala inativa."
            );
        }

        if (!inicio.isBefore(fim)) {
            throw new IllegalArgumentException(
                "A data de início deve ser anterior à data de fim."
            );
        }
    }

    // ===== Política de conflito =====

    public boolean conflitaCom(Reserva outra) {

        if (outra == null) {
            throw new IllegalArgumentException(
                "A reserva para comparação é obrigatória."
            );
        }

        if (!this.estaAtiva() || !outra.estaAtiva()) {
            return false;
        }

        if (!mesmaSala(outra)) {
            return false;
        }

        return this.inicio.isBefore(outra.fim)
                && outra.inicio.isBefore(this.fim);
    }

    private boolean mesmaSala(Reserva outra) {

        if (this.sala == outra.sala) {
            return true;
        }

        Integer idSalaAtual = this.sala.getId();
        Integer idOutraSala = outra.sala.getId();

        return idSalaAtual != null
                && idOutraSala != null
                && idSalaAtual.equals(idOutraSala);
    }

    // ===== Regras de estado =====

    public void cancelar() {

        if (!estaAtiva()) {
            throw new IllegalStateException(
                "A reserva já está cancelada."
            );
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
        return String.format(
            "Reserva #%s [%s - %s] %s (%s)",
            id,
            inicio,
            fim,
            sala.getNome(),
            status
        );
    }
}
