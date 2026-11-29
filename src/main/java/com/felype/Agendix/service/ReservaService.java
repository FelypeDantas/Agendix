
package com.felype.Agendix.service;

import com.felype.Agendix.model.Reserva;
import com.felype.Agendix.model.Sala;
import com.felype.Agendix.model.Usuario;

import com.felype.Agendix.repository.ReservaRepository;
import com.felype.Agendix.repository.SalaRepository;
import com.felype.Agendix.repository.UsuarioRepository;

import com.felype.Agendix.exception.BadRequestException;
import com.felype.Agendix.exception.ConflictException;
import com.felype.Agendix.exception.ResourceNotFoundException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ReservaService {

    private final ReservaRepository reservaRepository;
    private final SalaRepository salaRepository;
    private final UsuarioRepository usuarioRepository;

    public ReservaService(
            ReservaRepository reservaRepository,
            SalaRepository salaRepository,
            UsuarioRepository usuarioRepository) {

        this.reservaRepository = reservaRepository;
        this.salaRepository = salaRepository;
        this.usuarioRepository = usuarioRepository;
    }

    // ========================================
    // LISTAR RESERVAS
    // ========================================

    @Transactional(readOnly = true)
    public List<Reserva> listarTodas() {
        return reservaRepository.findAll();
    }

    // ========================================
    // BUSCAR RESERVA POR ID
    // ========================================

    @Transactional(readOnly = true)
    public Reserva buscarPorId(Integer id) {

        validarId(id, "reserva");

        return reservaRepository.findById(id)
                .orElseThrow(() ->
                    new ResourceNotFoundException(
                        "Reserva não encontrada: " + id
                    )
                );
    }

    // ========================================
    // CRIAR RESERVA
    // ========================================

    @Transactional
    public Reserva criarReserva(
            Integer salaId,
            Integer usuarioId,
            LocalDateTime inicio,
            LocalDateTime fim) {

        // Validar informações recebidas
        validarId(salaId, "sala");
        validarId(usuarioId, "usuário");
        validarHorario(inicio, fim);

        // Buscar sala
        Sala sala = salaRepository.findById(salaId)
                .orElseThrow(() ->
                    new ResourceNotFoundException(
                        "Sala não encontrada: " + salaId
                    )
                );

        // Buscar usuário
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() ->
                    new ResourceNotFoundException(
                        "Usuário não encontrado: " + usuarioId
                    )
                );

        // Verificar disponibilidade da sala
        if (!sala.isAtiva()) {
            throw new BadRequestException(
                "Não é possível reservar uma sala inativa."
            );
        }

        // Verificar conflitos
        verificarConflitos(sala.getId(), inicio, fim);

        // Criar reserva
        Reserva novaReserva = new Reserva(
            sala,
            usuario,
            inicio,
            fim
        );

        return reservaRepository.save(novaReserva);
    }

    // ========================================
    // CANCELAR RESERVA
    // ========================================

    @Transactional
    public Reserva cancelarReserva(Integer reservaId) {

        Reserva reserva = buscarPorId(reservaId);

        if (reserva.getStatus() == Reserva.Status.CANCELADA) {
            throw new BadRequestException(
                "Esta reserva já está cancelada."
            );
        }

        reserva.cancelar();

        return reservaRepository.save(reserva);
    }

    // ========================================
    // REMOVER RESERVA
    // ========================================

    @Transactional
    public void remover(Integer id) {

        Reserva reserva = buscarPorId(id);

        reservaRepository.delete(reserva);
    }

    // ========================================
    // VERIFICAR CONFLITOS
    // ========================================

    private void verificarConflitos(
            Integer salaId,
            LocalDateTime inicio,
            LocalDateTime fim) {

        List<Reserva> conflitos =
                reservaRepository
                    .findBySalaIdAndStatusAndInicioLessThanAndFimGreaterThan(
                        salaId,
                        Reserva.Status.ATIVA,
                        fim,
                        inicio
                    );

        if (!conflitos.isEmpty()) {
            throw new ConflictException(
                "A sala já possui uma reserva neste período."
            );
        }
    }

    // ========================================
    // VALIDAR HORÁRIOS
    // ========================================

    private void validarHorario(
            LocalDateTime inicio,
            LocalDateTime fim) {

        if (inicio == null || fim == null) {
            throw new BadRequestException(
                "As datas de início e término são obrigatórias."
            );
        }

        if (!inicio.isBefore(fim)) {
            throw new BadRequestException(
                "A data de início deve ser anterior à data de término."
            );
        }
    }

    // ========================================
    // VALIDAR IDENTIFICADORES
    // ========================================

    private void validarId(Integer id, String entidade) {

        if (id == null || id <= 0) {
            throw new BadRequestException(
                "ID de " + entidade + " inválido."
            );
        }
    }
}
