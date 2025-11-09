package com.felype.Agendix.controller;

import com.felype.Agendix.dto.CreateReservaRequest;
import com.felype.Agendix.dto.ReservaDTO;
import com.felype.Agendix.model.Reserva;
import com.felype.Agendix.service.ReservaService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/reservas")
public class ReservaController {

    private final ReservaService reservaService;

    public ReservaController(ReservaService reservaService) { this.reservaService = reservaService; }

    @GetMapping
    public List<ReservaDTO> listar() {
        return reservaService.listarTodas().stream()
                .map(r -> new ReservaDTO(r.getId(), r.getSala().getId(), r.getUsuario().getId(), r.getInicio(), r.getFim(), r.getStatus()))
                .collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    public ReservaDTO buscar(@PathVariable Integer id) {
        Reserva r = reservaService.buscarPorId(id);
        return new ReservaDTO(r.getId(), r.getSala().getId(), r.getUsuario().getId(), r.getInicio(), r.getFim(), r.getStatus());
    }

    @PostMapping
    public ResponseEntity<ReservaDTO> criar(@Valid @RequestBody CreateReservaRequest req) {
        Reserva criado = reservaService.criarReserva(req.salaId(), req.usuarioId(), req.inicio(), req.fim());
        ReservaDTO out = new ReservaDTO(criado.getId(), criado.getSala().getId(), criado.getUsuario().getId(), criado.getInicio(), criado.getFim(), criado.getStatus());
        return ResponseEntity.created(URI.create("/api/v1/reservas/" + criado.getId())).body(out);
    }

    @PostMapping("/{id}/cancelar")
    public ReservaDTO cancelar(@PathVariable Integer id) {
        Reserva atualizado = reservaService.cancelarReserva(id);
        return new ReservaDTO(atualizado.getId(), atualizado.getSala().getId(), atualizado.getUsuario().getId(), atualizado.getInicio(), atualizado.getFim(), atualizado.getStatus());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remover(@PathVariable Integer id) {
        reservaService.remover(id);
        return ResponseEntity.noContent().build();
    }
}
