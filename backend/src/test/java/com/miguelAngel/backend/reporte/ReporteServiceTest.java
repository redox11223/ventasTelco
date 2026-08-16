package com.miguelAngel.backend.reporte;

import com.miguelAngel.backend.reporte.dto.FiltroResumen;
import com.miguelAngel.backend.reporte.dto.ResumenVentasResponse;
import com.miguelAngel.backend.venta.ConteoEstadoProjection;
import com.miguelAngel.backend.venta.EstadoVenta;
import com.miguelAngel.backend.venta.VentaRepo;
import com.miguelAngel.backend.venta.VentasPorDiaProjection;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReporteServiceTest {

  @Mock
  private VentaRepo ventaRepo;

  private ReporteService reporteService;

  @BeforeEach
  void setUp() {
    reporteService = new ReporteService(ventaRepo);
  }

  @Test
  void obtenerResumenCompletaEstadosYSerieDiaria() {
    LocalDate desde = LocalDate.of(2026, 8, 1);
    LocalDate hasta = LocalDate.of(2026, 8, 2);
    LocalDateTime desdeHora = desde.atStartOfDay();
    LocalDateTime hastaExclusiva = hasta.plusDays(1).atStartOfDay();

    when(ventaRepo.contarPorEstadoDelEquipo(4L, desdeHora, hastaExclusiva))
            .thenReturn(List.of(
                    conteo(EstadoVenta.APROBADA, 2L),
                    conteo(EstadoVenta.RECHAZADA, 1L)
            ));
    when(ventaRepo.sumarMontoAprobadoDelEquipo(4L, desdeHora, hastaExclusiva))
            .thenReturn(new BigDecimal("180.50"));
    when(ventaRepo.agruparVentasPorDiaDelEquipo(4L, desdeHora, hastaExclusiva))
            .thenReturn(List.of(
                    ventaDia(desde, 2L, new BigDecimal("150.00")),
                    ventaDia(hasta, 1L, new BigDecimal("80.00"))
            ));

    ResumenVentasResponse respuesta = reporteService.obtenerResumen(
            4L,
            new FiltroResumen(desde, hasta)
    );

    assertEquals(0L, respuesta.conteosPorEstado().get(EstadoVenta.PENDIENTE));
    assertEquals(2L, respuesta.conteosPorEstado().get(EstadoVenta.APROBADA));
    assertEquals(1L, respuesta.conteosPorEstado().get(EstadoVenta.RECHAZADA));
    assertEquals(new BigDecimal("180.50"), respuesta.montoTotalAprobadas());
    assertEquals(2L, respuesta.ventasPorDia().get(desde).count());
    assertEquals(new BigDecimal("80.00"), respuesta.ventasPorDia().get(hasta).monto());

    verify(ventaRepo).contarPorEstadoDelEquipo(4L, desdeHora, hastaExclusiva);
    verify(ventaRepo).sumarMontoAprobadoDelEquipo(4L, desdeHora, hastaExclusiva);
    verify(ventaRepo).agruparVentasPorDiaDelEquipo(4L, desdeHora, hastaExclusiva);
  }

  @Test
  void obtenerResumenSinVentasDevuelveCeros() {
    LocalDate fecha = LocalDate.of(2026, 8, 16);
    LocalDateTime desde = fecha.atStartOfDay();
    LocalDateTime hasta = fecha.plusDays(1).atStartOfDay();
    when(ventaRepo.contarPorEstadoDelEquipo(4L, desde, hasta)).thenReturn(List.of());
    when(ventaRepo.sumarMontoAprobadoDelEquipo(4L, desde, hasta)).thenReturn(null);
    when(ventaRepo.agruparVentasPorDiaDelEquipo(4L, desde, hasta)).thenReturn(List.of());

    ResumenVentasResponse respuesta = reporteService.obtenerResumen(
            4L,
            new FiltroResumen(fecha, fecha)
    );

    assertEquals(BigDecimal.ZERO, respuesta.montoTotalAprobadas());
    assertEquals(0L, respuesta.conteosPorEstado().get(EstadoVenta.PENDIENTE));
    assertEquals(0L, respuesta.conteosPorEstado().get(EstadoVenta.APROBADA));
    assertEquals(0L, respuesta.conteosPorEstado().get(EstadoVenta.RECHAZADA));
    assertEquals(0, respuesta.ventasPorDia().size());
  }

  private ConteoEstadoProjection conteo(EstadoVenta estado, Long cantidad) {
    return new ConteoEstadoProjection() {
      @Override
      public EstadoVenta getEstado() {
        return estado;
      }

      @Override
      public Long getCantidad() {
        return cantidad;
      }
    };
  }

  private VentasPorDiaProjection ventaDia(
          LocalDate fecha,
          Long cantidad,
          BigDecimal monto) {
    return new VentasPorDiaProjection() {
      @Override
      public LocalDate getFecha() {
        return fecha;
      }

      @Override
      public Long getCantidad() {
        return cantidad;
      }

      @Override
      public BigDecimal getMonto() {
        return monto;
      }
    };
  }
}
