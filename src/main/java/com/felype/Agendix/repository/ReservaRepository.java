
package com.felype.Agendix.repository;

import com.felype.Agendix.model.Reserva;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ReservaRepository extends JpaRepository<Reserva, Integer> {

    // Buscar todas as reservas de uma sala
    List<Reserva> findBySalaId(Integer salaId);

    // Buscar todas as reservas de um usuário
    List<Reserva> findByUsuarioId(Integer usuarioId);

    // Buscar reservas ativas de uma sala
    List<Reserva> findBySalaIdAndStatus(
            Integer salaId,
            Reserva.Status status
    );

    // Buscar reservas ativas de um usuário
    List<Reserva> findByUsuarioIdAndStatus(
            Integer usuarioId,
            Reserva.Status status
    );

    // Verificar conflitos de horário
    List<Reserva> findBySalaIdAndStatusAndInicioLessThanAndFimGreaterThan(
            Integer salaId,
            Reserva.Status status,
            LocalDateTime fim,
            LocalDateTime inicio
    );

    // Contar reservas de uma sala
    long countBySalaId(Integer salaId);

    // Contar reservas de um usuário
    long countByUsuarioId(Integer usuarioId);
}
