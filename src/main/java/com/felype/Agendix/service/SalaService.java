package com.felype.Agendix.service;

import com.felype.Agendix.model.Sala;
import com.felype.Agendix.repository.SalaRepository;
import com.felype.Agendix.exception.ResourceNotFoundException;
import com.felype.Agendix.exception.BadRequestException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SalaService {

    private final SalaRepository salaRepository;

    public SalaService(SalaRepository salaRepository) {
        this.salaRepository = salaRepository;
    }

    public List<Sala> listarTodas() {
        return salaRepository.findAll();
    }

    public Sala buscarPorId(Integer id) {
        return salaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sala não encontrada: " + id));
    }

    @Transactional
    public Sala criar(Sala sala) {
        if (sala.getCapacidade() <= 0) {
            throw new BadRequestException("Capacidade deve ser positiva.");
        }
        return salaRepository.save(sala);
    }

    @Transactional
    public Sala atualizar(Integer id, Sala input) {
        Sala existente = buscarPorId(id);
        if (input.getCapacidade() <= 0) {
            throw new BadRequestException("Capacidade deve ser positiva.");
        }
        existente = new Sala(existente.getId(), input.getNome(), input.getCapacidade(), input.isAtiva());
        // Note: se sua entidade tiver setters, você pode atualizar campos; aqui usamos construtor novo
        // Para persistir com ID, setamos manualmente (ou preferir usar setters).
        existente = salaRepository.save(existente);
        return existente;
    }

    @Transactional
    public void remover(Integer id) {
        Sala sala = buscarPorId(id);
        salaRepository.delete(sala);
    }
}

