package com.miguelAngel.backend.venta.dto;

import com.miguelAngel.backend.venta.EstadoVenta;
import jakarta.validation.constraints.AssertTrue;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

public record FiltroMisVentas(
        EstadoVenta estado,

        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate desde,

        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate hasta
) {
  @AssertTrue(message = "El rango de fechas no es válido")
  public boolean isRangoValido(){
    return desde == null || hasta == null || !desde.isAfter(hasta);
  }
}
