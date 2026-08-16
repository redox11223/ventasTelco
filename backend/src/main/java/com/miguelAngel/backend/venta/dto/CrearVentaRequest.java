package com.miguelAngel.backend.venta.dto;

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

        @NotBlank
        @Size(max = 50)
        String planActual,

        @NotBlank
        @Size(max = 50)
        String planNuevo,

        @NotBlank
        @Size(max = 50)
        String codigoLlamada,

        @NotBlank
        @Size(max = 30)
        String producto,

        @NotNull
        @DecimalMin(
                value = "0.01",
                message = "debe ser mayor que cero"
        )
        @Digits(integer = 8, fraction = 2)
        BigDecimal monto
) {
}
