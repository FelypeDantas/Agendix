package com.felype.Agendix.service;

import com.felype.Agendix.model.Usuario;
import com.felype.Agendix.repository.UsuarioRepository;
import com.felype.Agendix.exception.ResourceNotFoundException;
import com.felype.Agendix.exception.BadRequestException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;

    public UsuarioService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    public List<Usuario> listarTodos() {
        return usuarioRepository.findAll();
    }

    public Usuario buscarPorId(Integer id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado: " + id));
    }

    @Transactional
    public Usuario criar(Usuario usuario) {
        Optional<Usuario> byEmail = usuarioRepository.findByEmail(usuario.getEmail());
        if (byEmail.isPresent()) {
            throw new BadRequestException("Email já cadastrado: " + usuario.getEmail());
        }
        return usuarioRepository.save(usuario);
    }

    @Transactional
    public Usuario atualizar(Integer id, Usuario input) {
        Usuario existente = buscarPorId(id);
        // Exemplo simples: atualiza nome e email (verifique duplicidade)
        Optional<Usuario> other = usuarioRepository.findByEmail(input.getEmail());
        if (other.isPresent() && !other.get().getId().equals(id)) {
            throw new BadRequestException("Email já cadastrado: " + input.getEmail());
        }
        existente = new Usuario(existente.getId(), input.getNome(), input.getEmail());
        return usuarioRepository.save(existente);
    }

    @Transactional
    public void remover(Integer id) {
        Usuario u = buscarPorId(id);
        usuarioRepository.delete(u);
    }
}
