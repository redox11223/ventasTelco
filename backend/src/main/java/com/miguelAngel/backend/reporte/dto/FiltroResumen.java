package com.miguelAngel.backend.reporte.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

public record FiltroResumen(
        @NotNull(message = "La fecha desde es obligatoria")
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate desde,

        @NotNull(message = "La fecha hasta es obligatoria")
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate hasta
) {

  @AssertTrue(message = "El rango de fechas no es válido")
  public boolean isRangoValido() {
    return desde == null || hasta == null || !desde.isAfter(hasta);
  }
}
