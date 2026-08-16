package com.miguelAngel.backend.reporte;

import com.miguelAngel.backend.reporte.dto.FiltroResumen;
import com.miguelAngel.backend.reporte.dto.ResumenVentasResponse;
import com.miguelAngel.backend.reporte.dto.VentasPorDiaResponse;
import com.miguelAngel.backend.venta.ConteoEstadoProjection;
import com.miguelAngel.backend.venta.EstadoVenta;
import com.miguelAngel.backend.venta.VentaRepo;
import com.miguelAngel.backend.venta.VentasPorDiaProjection;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.Map;
import java.util.TreeMap;

@Service
@RequiredArgsConstructor
public class ReporteService {

  private final VentaRepo ventaRepo;

  @Transactional(readOnly = true)
  public ResumenVentasResponse obtenerResumen(
          Long supervisorId,
          FiltroResumen filtro) {
    LocalDateTime desde = filtro.desde().atStartOfDay();
    LocalDateTime hastaExclusiva = filtro.hasta().plusDays(1).atStartOfDay();

    Map<EstadoVenta, Long> conteos = crearConteosEnCero();
    for (ConteoEstadoProjection proyeccion :
            ventaRepo.contarPorEstadoDelEquipo(supervisorId, desde, hastaExclusiva)) {
      conteos.put(proyeccion.getEstado(), proyeccion.getCantidad());
    }

    BigDecimal montoAprobado =
            ventaRepo.sumarMontoAprobadoDelEquipo(supervisorId, desde, hastaExclusiva);
    if (montoAprobado == null) {
      montoAprobado = BigDecimal.ZERO;
    }

    Map<LocalDate, VentasPorDiaResponse> ventasPorDia = new TreeMap<>();
    for (VentasPorDiaProjection proyeccion :
            ventaRepo.agruparVentasPorDiaDelEquipo(supervisorId, desde, hastaExclusiva)) {
      ventasPorDia.put(
              proyeccion.getFecha(),
              new VentasPorDiaResponse(proyeccion.getCantidad(), proyeccion.getMonto())
      );
    }

    return new ResumenVentasResponse(
            filtro.desde(),
            filtro.hasta(),
            conteos,
            montoAprobado,
            ventasPorDia
    );
  }

  private Map<EstadoVenta, Long> crearConteosEnCero() {
    Map<EstadoVenta, Long> conteos = new EnumMap<>(EstadoVenta.class);
    for (EstadoVenta estado : EstadoVenta.values()) {
      conteos.put(estado, 0L);
    }
    return conteos;
  }
}
