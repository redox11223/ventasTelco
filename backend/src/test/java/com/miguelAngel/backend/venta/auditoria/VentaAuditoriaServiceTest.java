package com.miguelAngel.backend.venta.auditoria;

import com.miguelAngel.backend.usuario.Usuario;
import com.miguelAngel.backend.venta.EstadoVenta;
import com.miguelAngel.backend.venta.Venta;
import com.miguelAngel.backend.venta.auditoria.dto.AuditoriaVentaResponse;
import com.miguelAngel.backend.venta.auditoria.dto.FiltroAuditoriaVentas;
import com.miguelAngel.backend.venta.auditoria.dto.ResumenAuditoriaResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VentaAuditoriaServiceTest {

  @Mock
  private VentaAuditoriaRepo auditoriaRepo;

  @InjectMocks
  private VentaAuditoriaService auditoriaService;

  @Test
  void listarMapeaSoloDatosNecesariosParaAdministracion() {
    Venta venta = mock(Venta.class);
    Usuario agente = mock(Usuario.class);
    Usuario operador = mock(Usuario.class);
    VentaAuditoria auditoria = mock(VentaAuditoria.class);
    LocalDateTime fecha = LocalDateTime.of(2026, 8, 16, 10, 30);

    when(venta.getId()).thenReturn(25L);
    when(venta.getCodigoLlamada()).thenReturn("CALL-001");
    when(venta.getNombreCliente()).thenReturn("Ana Torres");
    when(venta.getAgente()).thenReturn(agente);
    when(agente.getUsername()).thenReturn("agente1");
    when(operador.getId()).thenReturn(3L);
    when(operador.getUsername()).thenReturn("back1");
    when(auditoria.getId()).thenReturn(10L);
    when(auditoria.getVenta()).thenReturn(venta);
    when(auditoria.getUsuario()).thenReturn(operador);
    when(auditoria.getEstadoAnterior()).thenReturn(EstadoVenta.PENDIENTE);
    when(auditoria.getEstadoNuevo()).thenReturn(EstadoVenta.APROBADA);
    when(auditoria.getFecha()).thenReturn(fecha);

    PageRequest pageable = PageRequest.of(0, 20);
    when(auditoriaRepo.findAll(any(Specification.class), eq(pageable)))
            .thenReturn(new PageImpl<>(List.of(auditoria)));

    AuditoriaVentaResponse response = auditoriaService
            .listar(filtroVacio(), pageable)
            .getContent()
            .getFirst();

    assertEquals(10L, response.id());
    assertEquals(25L, response.ventaId());
    assertEquals("CALL-001", response.codigoLlamada());
    assertEquals("agente1", response.agenteUsername());
    assertEquals("back1", response.usuarioUsername());
    assertEquals(EstadoVenta.APROBADA, response.estadoNuevo());
  }

  @Test
  void obtenerResumenCalculaPorcentaje() {
    when(auditoriaRepo.count(any(Specification.class)))
            .thenReturn(20L, 14L, 6L);

    ResumenAuditoriaResponse response =
            auditoriaService.obtenerResumen(filtroVacio());

    assertEquals(20L, response.totalProcesadas());
    assertEquals(14L, response.aprobadas());
    assertEquals(6L, response.rechazadas());
    assertEquals(new BigDecimal("70.00"), response.porcentajeAprobacion());
  }

  @Test
  void obtenerResumenSinRegistrosDevuelvePorcentajeCero() {
    when(auditoriaRepo.count(any(Specification.class)))
            .thenReturn(0L, 0L, 0L);

    ResumenAuditoriaResponse response =
            auditoriaService.obtenerResumen(filtroVacio());

    assertEquals(BigDecimal.ZERO, response.porcentajeAprobacion());
  }

  private FiltroAuditoriaVentas filtroVacio() {
    return new FiltroAuditoriaVentas(null, null, null, null, null);
  }
}
