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

@RestController
@RequestMapping("/api/v1/reservas")
public class ReservaController {

    private final ReservaService reservaService;

    public ReservaController(ReservaService reservaService) {
        this.reservaService = reservaService;
    }

    @GetMapping
    public List<ReservaDTO> listar() {

        return reservaService.listarTodas()
                .stream()
                .map(this::converterParaDTO)
                .toList();
    }

    @GetMapping("/{id}")
    public ReservaDTO buscar(@PathVariable Integer id) {

        Reserva reserva = reservaService.buscarPorId(id);

        return converterParaDTO(reserva);
    }

    @PostMapping
    public ResponseEntity<ReservaDTO> criar(
            @Valid @RequestBody CreateReservaRequest request) {

        Reserva reserva = reservaService.criarReserva(
                request.salaId(),
                request.usuarioId(),
                request.inicio(),
                request.fim()
        );

        ReservaDTO dto = converterParaDTO(reserva);

        URI location = URI.create(
                "/api/v1/reservas/" + reserva.getId()
        );

        return ResponseEntity.created(location).body(dto);
    }

    @PostMapping("/{id}/cancelar")
    public ReservaDTO cancelar(@PathVariable Integer id) {

        Reserva reserva = reservaService.cancelarReserva(id);

        return converterParaDTO(reserva);
    }

    private ReservaDTO converterParaDTO(Reserva reserva) {

        return new ReservaDTO(
                reserva.getId(),
                reserva.getSala().getId(),
                reserva.getSala().getNome(),
                reserva.getUsuario().getId(),
                reserva.getUsuario().getNome(),
                reserva.getInicio(),
                reserva.getFim(),
                reserva.getStatus()
        );
    }
}
