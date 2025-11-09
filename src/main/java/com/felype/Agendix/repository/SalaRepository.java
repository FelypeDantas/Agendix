package com.felype.Agendix.repository;

import com.felype.Agendix.model.Sala;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repositório de acesso às salas.
 * Fornece métodos básicos de CRUD e consultas adicionais.
 */
@Repository
public interface SalaRepository extends JpaRepository<Sala, Integer> {

    /**
     * Retorna todas as salas ativas (disponíveis para reserva).
     */
    List<Sala> findByAtivaTrue();

    /**
     * Retorna salas filtradas por nome (busca parcial).
     */
    List<Sala> findByNomeContainingIgnoreCase(String nome);
}

