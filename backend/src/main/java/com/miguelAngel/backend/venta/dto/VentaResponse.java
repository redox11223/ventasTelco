package com.miguelAngel.backend.venta.dto;

import com.miguelAngel.backend.venta.EstadoVenta;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record VentaResponse(
        Long id,
        Long agenteId,
        String agenteUsername,
        String dniCliente,
        String nombreCliente,
        String telefonoCliente,
        String direccionCliente,
        String planActual,
        String planNuevo,
        String codigoLlamada,
        String producto,
        BigDecimal monto,
        EstadoVenta estado,
        String motivoRechazo,
        LocalDateTime fechaRegistro,
        LocalDateTime fechaValidacion,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
