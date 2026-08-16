package com.miguelAngel.backend.venta.auditoria.dto;

import java.math.BigDecimal;

public record ResumenAuditoriaResponse(
        long totalProcesadas,
        long aprobadas,
        long rechazadas,
        BigDecimal porcentajeAprobacion
) {
}
