package com.miguelAngel.backend.venta.auditoria.dto;

import com.miguelAngel.backend.venta.EstadoVenta;

import java.time.LocalDateTime;

public record AuditoriaVentaResponse(
        Long id,
        Long ventaId,
        String codigoLlamada,
        String nombreCliente,
        String agenteUsername,
        EstadoVenta estadoAnterior,
        EstadoVenta estadoNuevo,
        String motivo,
        Long usuarioId,
        String usuarioUsername,
        LocalDateTime fecha
) {
}
