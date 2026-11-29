package com.felype.Agendix.service;

import com.felype.Agendix.model.Usuario;
import com.felype.Agendix.repository.UsuarioRepository;
import com.felype.Agendix.exception.ResourceNotFoundException;
import com.felype.Agendix.exception.BadRequestException;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder) {

        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // ========================================
    // LISTAR USUÁRIOS
    // ========================================

    @Transactional(readOnly = true)
    public List<Usuario> listarTodos() {
        return usuarioRepository.findAll();
    }

    // ========================================
    // BUSCAR USUÁRIO POR ID
    // ========================================

    @Transactional(readOnly = true)
    public Usuario buscarPorId(Integer id) {

        if (id == null || id <= 0) {
            throw new BadRequestException("ID de usuário inválido.");
        }

        return usuarioRepository.findById(id)
                .orElseThrow(() ->
                    new ResourceNotFoundException(
                        "Usuário não encontrado: " + id
                    )
                );
    }

    // ========================================
    // CADASTRAR USUÁRIO
    // ========================================

    @Transactional
    public Usuario criar(Usuario usuario) {

        validarUsuario(usuario);

        String email = usuario.getEmail().trim().toLowerCase();

        verificarEmailDisponivel(email);

        usuario.setNome(usuario.getNome().trim());
        usuario.setEmail(email);

        usuario.setSenha(
            passwordEncoder.encode(usuario.getSenha())
        );

        return usuarioRepository.save(usuario);
    }

    // ========================================
    // ATUALIZAR USUÁRIO
    // ========================================

    @Transactional
    public Usuario atualizar(Integer id, Usuario input) {

        Usuario existente = buscarPorId(id);

        validarUsuario(input);

        String email = input.getEmail().trim().toLowerCase();

        Optional<Usuario> usuarioComEmail =
                usuarioRepository.findByEmail(email);

        if (usuarioComEmail.isPresent()
                && !usuarioComEmail.get().getId().equals(id)) {

            throw new BadRequestException(
                "Este e-mail já está cadastrado."
            );
        }

        // Atualiza somente os campos permitidos.
        existente.setNome(input.getNome().trim());
        existente.setEmail(email);

        // A senha existente é preservada.
        // Alterações de senha devem ter uma operação própria.

        return usuarioRepository.save(existente);
    }

    // ========================================
    // REMOVER USUÁRIO
    // ========================================

    @Transactional
    public void remover(Integer id) {

        Usuario usuario = buscarPorId(id);

        usuarioRepository.delete(usuario);
    }

    // ========================================
    // VALIDAÇÕES
    // ========================================

    private void validarUsuario(Usuario usuario) {

        if (usuario == null) {
            throw new BadRequestException(
                "Os dados do usuário são obrigatórios."
            );
        }

        if (usuario.getNome() == null
                || usuario.getNome().isBlank()) {

            throw new BadRequestException(
                "O nome do usuário é obrigatório."
            );
        }

        if (usuario.getEmail() == null
                || usuario.getEmail().isBlank()) {

            throw new BadRequestException(
                "O e-mail do usuário é obrigatório."
            );
        }
    }

    private void verificarEmailDisponivel(String email) {

        if (usuarioRepository.findByEmail(email).isPresent()) {

            throw new BadRequestException(
                "Este e-mail já está cadastrado."
            );
        }
    }
}
