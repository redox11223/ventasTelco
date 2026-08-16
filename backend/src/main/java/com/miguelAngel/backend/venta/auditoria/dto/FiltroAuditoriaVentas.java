package com.miguelAngel.backend.venta.auditoria.dto;

import com.miguelAngel.backend.venta.EstadoVenta;
import jakarta.validation.constraints.AssertTrue;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

public record FiltroAuditoriaVentas(
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate desde,

        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate hasta,

        EstadoVenta resultado,
        String operador,
        String codigoLlamada
) {
  @AssertTrue(message = "El rango de fechas no es válido")
  public boolean isRangoValido() {
    return desde == null || hasta == null || !desde.isAfter(hasta);
  }

  @AssertTrue(message = "El resultado debe ser APROBADA o RECHAZADA")
  public boolean isResultadoValido() {
    return resultado == null || resultado != EstadoVenta.PENDIENTE;
  }
}
