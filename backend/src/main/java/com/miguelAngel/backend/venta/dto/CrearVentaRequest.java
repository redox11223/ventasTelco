package com.miguelAngel.backend.venta.dto;

import com.miguelAngel.backend.venta.PlanVenta;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record CrearVentaRequest(
        @NotBlank
        @Pattern(
                regexp = "^(\\d{8}|\\d{11})$",
                message = "debe contener 8 dígitos para DNI o 11 para RUC"
        )
        String dniCliente,

        @NotBlank
        @Size(max = 150)
        String nombreCliente,

        @NotBlank
        @Pattern(
                regexp = "^\\d{9}$",
                message = "debe contener exactamente 9 dígitos"
        )
        String telefonoCliente,

        @NotBlank
        @Size(max = 255)
        String direccionCliente,

        @NotNull(message = "El plan actual es obligatorio")
        PlanVenta planActual,

        @NotNull(message = "El plan nuevo es obligatorio")
        PlanVenta planNuevo,

        @NotNull
        @DecimalMin(
                value = "0.01",
                message = "debe ser mayor que cero"
        )
        @Digits(integer = 8, fraction = 2)
        BigDecimal monto
) {
  @AssertTrue(message = "El plan nuevo no puede ser SIN_PLAN")
  public boolean isPlanNuevoValido() {
    return planNuevo == null || planNuevo != PlanVenta.SIN_PLAN;
  }

  @AssertTrue(message = "El plan nuevo debe ser diferente al plan actual")
  public boolean isCambioPlanValido() {
    return planActual == null || planNuevo == null || planActual != planNuevo;
  }
}
