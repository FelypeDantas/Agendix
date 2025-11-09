package com.felype.Agendix.repository;

import com.felype.Agendix.model.Reserva;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repositório de reservas, com métodos personalizados para verificar conflitos e filtrar por sala/usuário.
 */
@Repository
public interface ReservaRepository extends JpaRepository<Reserva, Integer> {

    /**
     * Retorna todas as reservas associadas a uma determinada sala.
     */
    List<Reserva> findBySalaId(Integer salaId);

    /**
     * Retorna todas as reservas de um determinado usuário.
     */
    List<Reserva> findByUsuarioId(Integer usuarioId);

    /**
     * Busca reservas que se sobrepõem a um determinado intervalo de tempo.
     * Ideal para verificar conflitos diretamente via banco.
     * Intervalo semiaberto: [início, fim)
     * - Fim == início é permitido
     * - Início < fim é conflito
     */
    List<Reserva> findBySalaIdAndStatusAndInicioLessThanAndFimGreaterThan(
            Integer salaId,
            Reserva.Status status,
            LocalDateTime fim,
            LocalDateTime inicio
    );
}
