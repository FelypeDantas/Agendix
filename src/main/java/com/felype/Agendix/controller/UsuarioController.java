
package com.felype.Agendix.controller;

import com.felype.Agendix.dto.UsuarioDTO;
import com.felype.Agendix.model.Usuario;
import com.felype.Agendix.service.UsuarioService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping
    public List<UsuarioDTO> listar() {

        return usuarioService.listarTodos()
                .stream()
                .map(this::converterParaDTO)
                .toList();
    }

    @GetMapping("/{id}")
    public UsuarioDTO buscar(@PathVariable Integer id) {

        Usuario usuario = usuarioService.buscarPorId(id);

        return converterParaDTO(usuario);
    }

    @PostMapping
    public ResponseEntity<UsuarioDTO> criarUsuario(
            @Valid @RequestBody UsuarioDTO dto) {

        Usuario input = new Usuario(
                dto.nome(),
                dto.email()
        );

        Usuario novoUsuario = usuarioService.criar(input);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(converterParaDTO(novoUsuario));
    }

    @PutMapping("/{id}")
    public UsuarioDTO atualizar(
            @PathVariable Integer id,
            @Valid @RequestBody UsuarioDTO dto) {

        Usuario input = new Usuario(
                id,
                dto.nome(),
                dto.email()
        );

        Usuario atualizado = usuarioService.atualizar(id, input);

        return converterParaDTO(atualizado);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remover(@PathVariable Integer id) {

        usuarioService.remover(id);

        return ResponseEntity.noContent().build();
    }

    private UsuarioDTO converterParaDTO(Usuario usuario) {

        return new UsuarioDTO(
                usuario.getId(),
                usuario.getNome(),
                usuario.getEmail()
        );
    }
}
