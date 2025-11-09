package com.felype.Agendix.controller;

import com.felype.Agendix.dto.UsuarioDTO;
import com.felype.Agendix.model.Usuario;
import com.felype.Agendix.repository.UsuarioRepository;
import com.felype.Agendix.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;
    private final UsuarioRepository usuarioRepository;

    public UsuarioController(UsuarioRepository usuarioRepository, UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
        this.usuarioRepository = usuarioRepository;
    }

    @GetMapping
    public List<UsuarioDTO> listar() {
        return usuarioService.listarTodos().stream()
                .map(u -> new UsuarioDTO(u.getId(), u.getNome(), u.getEmail()))
                .collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    public UsuarioDTO buscar(@PathVariable Integer id) {
        var u = usuarioService.buscarPorId(id);
        return new UsuarioDTO(u.getId(), u.getNome(), u.getEmail());
    }

    @PostMapping
    public ResponseEntity<Usuario> criarUsuario(@RequestBody Usuario usuario) {
        Usuario novoUsuario = usuarioRepository.save(usuario);
        return ResponseEntity.ok(novoUsuario);
    }


    @PutMapping("/{id}")
    public UsuarioDTO atualizar(@PathVariable Integer id, @Valid @RequestBody UsuarioDTO dto) {
        Usuario input = new Usuario(id, dto.nome(), dto.email());
        var atualizado = usuarioService.atualizar(id, input);
        return new UsuarioDTO(atualizado.getId(), atualizado.getNome(), atualizado.getEmail());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remover(@PathVariable Integer id) {
        usuarioService.remover(id);
        return ResponseEntity.noContent().build();
    }

    public UsuarioRepository getUsuarioRepository() {
        return usuarioRepository;
    }
}
