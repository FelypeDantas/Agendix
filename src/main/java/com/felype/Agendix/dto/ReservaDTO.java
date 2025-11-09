package com.felype.Agendix.dto;

import com.felype.Agendix.model.Reserva.Status;
import java.time.LocalDateTime;

public record ReservaDTO(
        Integer id,
        Integer salaId,
        Integer usuarioId,
        LocalDateTime inicio,
        LocalDateTime fim,
        Status status
) {}
