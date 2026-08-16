package com.miguelAngel.backend.reporte.dto;

import com.miguelAngel.backend.venta.EstadoVenta;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

public record ResumenVentasResponse(
        LocalDate desde,
        LocalDate hasta,
        Map<EstadoVenta, Long> conteosPorEstado,
        BigDecimal montoTotalAprobadas,
        Map<LocalDate, VentasPorDiaResponse> ventasPorDia
) {
}
