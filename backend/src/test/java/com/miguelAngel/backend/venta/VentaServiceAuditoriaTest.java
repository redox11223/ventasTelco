package com.miguelAngel.backend.venta;

import com.miguelAngel.backend.exception.EstadoVentaInvalidoException;
import com.miguelAngel.backend.usuario.Usuario;
import com.miguelAngel.backend.usuario.UsuarioRepo;
import com.miguelAngel.backend.venta.auditoria.VentaAuditoria;
import com.miguelAngel.backend.venta.auditoria.VentaAuditoriaRepo;
import com.miguelAngel.backend.venta.dto.RechazarVentaRequest;
import com.miguelAngel.backend.venta.mapper.VentaMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.any;

@ExtendWith(MockitoExtension.class)
class VentaServiceAuditoriaTest {

  @Mock private VentaRepo ventaRepo;
  @Mock private VentaMapper ventaMapper;
  @Mock private UsuarioRepo usuarioRepo;
  @Mock private VentaAuditoriaRepo auditoriaRepo;

  private VentaService ventaService;

  @BeforeEach
  void setUp() {
    ventaService = new VentaService(ventaRepo, ventaMapper, usuarioRepo, auditoriaRepo);
  }

  @Test
  void aprobarRegistraActorYCambioDeEstado() {
    Venta venta = ventaPendiente();
    Usuario operador = new Usuario();
    when(ventaRepo.findByIdForUpdate(8L)).thenReturn(Optional.of(venta));
    when(usuarioRepo.getReferenceById(3L)).thenReturn(operador);

    ventaService.aprobar(8L, 3L);

    ArgumentCaptor<VentaAuditoria> captor = ArgumentCaptor.forClass(VentaAuditoria.class);
    verify(auditoriaRepo).save(captor.capture());
    VentaAuditoria auditoria = captor.getValue();
    assertEquals(EstadoVenta.PENDIENTE, auditoria.getEstadoAnterior());
    assertEquals(EstadoVenta.APROBADA, auditoria.getEstadoNuevo());
    assertEquals(operador, auditoria.getUsuario());
    assertEquals(venta, auditoria.getVenta());
    assertTrue(auditoria.getMotivo() == null);
  }

  @Test
  void rechazarRegistraElMotivoNormalizado() {
    Venta venta = ventaPendiente();
    when(ventaRepo.findByIdForUpdate(8L)).thenReturn(Optional.of(venta));
    when(usuarioRepo.getReferenceById(3L)).thenReturn(new Usuario());

    ventaService.rechazar(8L, 3L, new RechazarVentaRequest("  Sin cobertura  "));

    ArgumentCaptor<VentaAuditoria> captor = ArgumentCaptor.forClass(VentaAuditoria.class);
    verify(auditoriaRepo).save(captor.capture());
    assertEquals(EstadoVenta.RECHAZADA, captor.getValue().getEstadoNuevo());
    assertEquals("Sin cobertura", captor.getValue().getMotivo());
  }

  @Test
  void noRegistraAuditoriaSiLaVentaYaFueProcesada() {
    Venta venta = new Venta();
    venta.setEstado(EstadoVenta.APROBADA);
    when(ventaRepo.findByIdForUpdate(8L)).thenReturn(Optional.of(venta));

    assertThrows(EstadoVentaInvalidoException.class, () -> ventaService.aprobar(8L, 3L));
    verify(auditoriaRepo, never()).save(any());
  }

  private Venta ventaPendiente() {
    Venta venta = new Venta();
    venta.setEstado(EstadoVenta.PENDIENTE);
    return venta;
  }
}
