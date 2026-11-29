
package com.felype.Agendix.repository;

import com.felype.Agendix.model.Sala;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import jakarta.persistence.LockModeType;

import java.util.List;
import java.util.Optional;

@Repository
public interface SalaRepository extends JpaRepository<Sala, Integer> {

    // Retorna todas as salas ativas
    List<Sala> findByAtivaTrue();

    // Pesquisa salas pelo nome
    List<Sala> findByNomeContainingIgnoreCase(String nome);

    // Verifica se já existe uma sala com determinado nome
    boolean existsByNomeIgnoreCase(String nome);

    // Verifica duplicidade durante a atualização
    boolean existsByNomeIgnoreCaseAndIdNot(String nome, Integer id);

    // Busca uma sala bloqueando alterações concorrentes durante a transação
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM Sala s WHERE s.id = :id")
    Optional<Sala> findByIdForUpdate(@Param("id") Integer id);
}
