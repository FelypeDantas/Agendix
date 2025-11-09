package com.felype.Agendix.repository;

import com.felype.Agendix.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repositório responsável pelos usuários do sistema.
 * Permite consultar usuários por e-mail (identificador único).
 */
@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {

    /**
     * Busca usuário pelo e-mail.
     * Útil para login e verificação de duplicidade.
     */
    Optional<Usuario> findByEmail(String email);
}
