package com.miguelAngel.backend.reporte.dto;

import java.math.BigDecimal;

public record VentasPorDiaResponse(
        long count,
        BigDecimal monto
) {
}
