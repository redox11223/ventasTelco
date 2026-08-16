package com.miguelAngel.backend.venta;

import com.miguelAngel.backend.usuario.Usuario;
import com.miguelAngel.backend.usuario.UsuarioRepo;
import com.miguelAngel.backend.venta.auditoria.VentaAuditoriaRepo;
import com.miguelAngel.backend.venta.dto.CrearVentaRequest;
import com.miguelAngel.backend.venta.mapper.VentaMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VentaServiceCreacionTest {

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
  void crearAsignaProductoPlanesYCodigoGenerado() {
    when(usuarioRepo.getReferenceById(2L)).thenReturn(new Usuario());
    when(ventaRepo.save(any(Venta.class))).thenAnswer(invocation -> invocation.getArgument(0));
    CrearVentaRequest request = request();

    ventaService.crear(2L, request);
    ventaService.crear(2L, request);

    ArgumentCaptor<Venta> captor = ArgumentCaptor.forClass(Venta.class);
    verify(ventaRepo, times(2)).save(captor.capture());
    Venta primera = captor.getAllValues().get(0);
    Venta segunda = captor.getAllValues().get(1);

    assertEquals("Sin plan", primera.getPlanActual());
    assertEquals("Internet 300 Mbps", primera.getPlanNuevo());
    assertEquals("FIJA_HOGAR", primera.getProducto());
    assertEquals(EstadoVenta.PENDIENTE, primera.getEstado());
    assertTrue(primera.getCodigoLlamada().matches("CALL-[0-9A-F]{12}"));
    assertNotEquals(primera.getCodigoLlamada(), segunda.getCodigoLlamada());
  }

  private CrearVentaRequest request() {
    return new CrearVentaRequest(
            "72845136",
            "Ana Torres",
            "987654321",
            "Av. Arequipa 123",
            PlanVenta.SIN_PLAN,
            PlanVenta.INTERNET_300_MBPS,
            new BigDecimal("89.90")
    );
  }
}
