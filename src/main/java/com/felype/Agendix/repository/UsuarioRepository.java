
package com.felype.Agendix.repository;

import com.felype.Agendix.model.Usuario;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UsuarioRepository
        extends JpaRepository<Usuario, Integer> {

    // Buscar usuário pelo e-mail
    Optional<Usuario> findByEmail(String email);

    // Verificar se um e-mail já está cadastrado
    boolean existsByEmail(String email);

    // Buscar usuário pelo e-mail ignorando maiúsculas e minúsculas
    Optional<Usuario> findByEmailIgnoreCase(String email);

    // Verificar duplicidade de e-mail durante atualização
    boolean existsByEmailAndIdNot(String email, Integer id);
}
