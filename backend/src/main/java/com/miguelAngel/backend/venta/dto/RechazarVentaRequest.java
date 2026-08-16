package com.miguelAngel.backend.venta.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RechazarVentaRequest(
        @NotBlank(message = "El motivo de rechazo es obligatorio")
        @Size(max = 255, message = "El motivo no puede superar 255 caracteres")
        String motivoRechazo
) {
}
