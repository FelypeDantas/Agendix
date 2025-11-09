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

import java.util.List;

@Service
public class ReservaService {

    private final ReservaRepository reservaRepository;
    private final SalaRepository salaRepository;
    private final UsuarioRepository usuarioRepository;

    public ReservaService(ReservaRepository reservaRepository,
                          SalaRepository salaRepository,
                          UsuarioRepository usuarioRepository) {
        this.reservaRepository = reservaRepository;
        this.salaRepository = salaRepository;
        this.usuarioRepository = usuarioRepository;
    }

    public List<Reserva> listarTodas() {
        return reservaRepository.findAll();
    }

    public Reserva buscarPorId(Integer id) {
        return reservaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reserva não encontrada: " + id));
    }

    @Transactional
    public Reserva criarReserva(Integer salaId, Integer usuarioId, java.time.LocalDateTime inicio, java.time.LocalDateTime fim) {
        Sala sala = salaRepository.findById(salaId)
                .orElseThrow(() -> new ResourceNotFoundException("Sala não encontrada: " + salaId));

        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado: " + usuarioId));

        if (!sala.isAtiva()) {
            throw new BadRequestException("Não é possível reservar sala inativa.");
        }

        if (!inicio.isBefore(fim)) {
            throw new BadRequestException("A data de início deve ser anterior à data de fim.");
        }

        // Checar conflitos via query otimizada (reservaRepository)
        List<Reserva> conflitos = reservaRepository.findBySalaIdAndStatusAndInicioLessThanAndFimGreaterThan(
                sala.getId(), Reserva.Status.ATIVA, fim, inicio);

        if (!conflitos.isEmpty()) {
            throw new ConflictException("Conflito detectado com reserva existente.");
        }

        Reserva nova = new Reserva(sala, usuario, inicio, fim);
        return reservaRepository.save(nova);
    }

    @Transactional
    public Reserva cancelarReserva(Integer reservaId) {
        Reserva r = buscarPorId(reservaId);
        if (r.getStatus() == Reserva.Status.CANCELADA) {
            throw new BadRequestException("Reserva já está cancelada.");
        }
        r.cancelar();
        return reservaRepository.save(r);
    }

    @Transactional
    public void remover(Integer id) {
        Reserva r = buscarPorId(id);
        reservaRepository.delete(r);
    }
}
