package com.felype.Agendix.controller;

import com.felype.Agendix.dto.SalaDTO;
import com.felype.Agendix.model.Sala;
import com.felype.Agendix.service.SalaService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/salas")
public class SalaController {

    private final SalaService salaService;

    public SalaController(SalaService salaService) { this.salaService = salaService; }

    @GetMapping
    public List<SalaDTO> listar() {
        return salaService.listarTodas().stream()
                .map(s -> new SalaDTO(s.getId(), s.getNome(), s.getCapacidade(), s.isAtiva()))
                .collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    public SalaDTO buscar(@PathVariable Integer id) {
        Sala s = salaService.buscarPorId(id);
        return new SalaDTO(s.getId(), s.getNome(), s.getCapacidade(), s.isAtiva());
    }

    @PostMapping
    public ResponseEntity<SalaDTO> criar(@Valid @RequestBody SalaDTO dto) {
        Sala sala = new Sala(dto.nome(), dto.capacidade(), dto.ativa() == null ? true : dto.ativa());
        Sala criado = salaService.criar(sala);
        SalaDTO out = new SalaDTO(criado.getId(), criado.getNome(), criado.getCapacidade(), criado.isAtiva());
        return ResponseEntity.created(URI.create("/api/v1/salas/" + criado.getId())).body(out);
    }

    @PutMapping("/{id}")
    public SalaDTO atualizar(@PathVariable Integer id, @Valid @RequestBody SalaDTO dto) {
        Sala sala = new Sala(dto.nome(), dto.capacidade(), dto.ativa() == null ? true : dto.ativa());
        Sala atualizado = salaService.atualizar(id, sala);
        return new SalaDTO(atualizado.getId(), atualizado.getNome(), atualizado.getCapacidade(), atualizado.isAtiva());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remover(@PathVariable Integer id) {
        salaService.remover(id);
        return ResponseEntity.noContent().build();
    }
}
