package com.miguelAngel.backend.venta;

import java.math.BigDecimal;
import java.time.LocalDate;

public interface VentasPorDiaProjection {
  LocalDate getFecha();
  Long getCantidad();
  BigDecimal getMonto();
}
