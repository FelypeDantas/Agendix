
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

    // ========================================
    // LISTAR SALAS
    // ========================================

    @Transactional(readOnly = true)
    public List<Sala> listarTodas() {
        return salaRepository.findAll();
    }

    // ========================================
    // BUSCAR SALA POR ID
    // ========================================

    @Transactional(readOnly = true)
    public Sala buscarPorId(Integer id) {

        if (id == null || id <= 0) {
            throw new BadRequestException("ID da sala inválido.");
        }

        return salaRepository.findById(id)
                .orElseThrow(() ->
                    new ResourceNotFoundException(
                        "Sala não encontrada: " + id
                    )
                );
    }

    // ========================================
    // CADASTRAR SALA
    // ========================================

    @Transactional
    public Sala criar(Sala sala) {

        validarSala(sala);

        sala.setNome(sala.getNome().trim());

        return salaRepository.save(sala);
    }

    // ========================================
    // ATUALIZAR SALA
    // ========================================

    @Transactional
    public Sala atualizar(Integer id, Sala input) {

        Sala existente = buscarPorId(id);

        validarSala(input);

        existente.setNome(input.getNome().trim());
        existente.setCapacidade(input.getCapacidade());
        existente.setAtiva(input.isAtiva());

        return salaRepository.save(existente);
    }

    // ========================================
    // REMOVER SALA
    // ========================================

    @Transactional
    public void remover(Integer id) {

        Sala sala = buscarPorId(id);

        salaRepository.delete(sala);
    }

    // ========================================
    // VALIDAÇÕES
    // ========================================

    private void validarSala(Sala sala) {

        if (sala == null) {
            throw new BadRequestException(
                "Os dados da sala são obrigatórios."
            );
        }

        if (sala.getNome() == null
                || sala.getNome().isBlank()) {

            throw new BadRequestException(
                "O nome da sala é obrigatório."
            );
        }

        if (sala.getCapacidade() <= 0) {

            throw new BadRequestException(
                "A capacidade deve ser maior que zero."
            );
        }
    }
}
