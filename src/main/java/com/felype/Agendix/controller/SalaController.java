package com.felype.Agendix.controller;

import com.felype.Agendix.dto.SalaDTO;
import com.felype.Agendix.model.Sala;
import com.felype.Agendix.service.SalaService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/salas")
public class SalaController {

    private final SalaService salaService;

    public SalaController(SalaService salaService) {
        this.salaService = salaService;
    }

    @GetMapping
    public List<SalaDTO> listar() {

        return salaService.listarTodas()
                .stream()
                .map(this::converterParaDTO)
                .toList();
    }

    @GetMapping("/{id}")
    public SalaDTO buscar(@PathVariable Integer id) {

        Sala sala = salaService.buscarPorId(id);

        return converterParaDTO(sala);
    }

    @PostMapping
    public ResponseEntity<SalaDTO> criar(
            @Valid @RequestBody SalaDTO dto) {

        boolean ativa = dto.ativa() == null || dto.ativa();

        Sala sala = new Sala(
                dto.nome(),
                dto.capacidade(),
                ativa
        );

        Sala criada = salaService.criar(sala);

        URI location = URI.create(
                "/api/v1/salas/" + criada.getId()
        );

        return ResponseEntity
                .created(location)
                .body(converterParaDTO(criada));
    }

    @PutMapping("/{id}")
    public SalaDTO atualizar(
            @PathVariable Integer id,
            @Valid @RequestBody SalaDTO dto) {

        Sala existente = salaService.buscarPorId(id);

        boolean ativa = dto.ativa() != null
                ? dto.ativa()
                : existente.isAtiva();

        Sala sala = new Sala(
                dto.nome(),
                dto.capacidade(),
                ativa
        );

        Sala atualizada = salaService.atualizar(id, sala);

        return converterParaDTO(atualizada);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remover(@PathVariable Integer id) {

        salaService.remover(id);

        return ResponseEntity.noContent().build();
    }

    private SalaDTO converterParaDTO(Sala sala) {

        return new SalaDTO(
                sala.getId(),
                sala.getNome(),
                sala.getCapacidade(),
                sala.isAtiva()
        );
    }
}
