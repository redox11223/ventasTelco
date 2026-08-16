package com.miguelAngel.backend.venta;

import com.miguelAngel.backend.security.UsuarioPrincipal;
import com.miguelAngel.backend.venta.dto.CrearVentaRequest;
import com.miguelAngel.backend.venta.dto.FiltroMisVentas;
import com.miguelAngel.backend.venta.dto.FiltroVentasEquipo;
import com.miguelAngel.backend.venta.dto.RechazarVentaRequest;
import com.miguelAngel.backend.venta.dto.VentaResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/ventas")
public class VentaController {
  private final VentaService ventaService;

  @PostMapping
  @PreAuthorize("hasRole('AGENTE')")
  public ResponseEntity<VentaResponse> crearVenta(
          @AuthenticationPrincipal UsuarioPrincipal usuarioPrincipal,
          @Valid @RequestBody CrearVentaRequest request) {
    VentaResponse response = ventaService.crear(usuarioPrincipal.getId(), request);
    return ResponseEntity.status(HttpStatus.CREATED).body(response);
  }

  @GetMapping("/mis-ventas")
  @PreAuthorize("hasRole('AGENTE')")
  public ResponseEntity<Page<VentaResponse>> listarMisVentas(@AuthenticationPrincipal UsuarioPrincipal usuarioPrincipal
          , @Valid @ModelAttribute FiltroMisVentas filtro
          , @PageableDefault(size = 20, sort = "fechaRegistro", direction = Sort.Direction.DESC) Pageable pageable) {
    var page = ventaService.listarMisVentas(usuarioPrincipal.getId(), filtro, pageable);
    return ResponseEntity.ok(page);
  }

  @GetMapping("/equipo")
  @PreAuthorize("hasRole('SUPERVISOR')")
  public ResponseEntity<Page<VentaResponse>> listarEquipo(
          @AuthenticationPrincipal UsuarioPrincipal usuarioPrincipal,
          @Valid @ModelAttribute FiltroVentasEquipo filtro,
          @PageableDefault(size = 20, sort = "fechaRegistro", direction = Sort.Direction.DESC)
          Pageable pageable) {
    return ResponseEntity.ok(
            ventaService.listarEquipo(usuarioPrincipal.getId(), filtro, pageable)
    );
  }

  @GetMapping("/pendientes")
  @PreAuthorize("hasRole('BACKOFFICE')")
  public ResponseEntity<Page<VentaResponse>> listarPendientes(
          @PageableDefault(size = 20, sort = "fechaRegistro", direction = Sort.Direction.ASC)
          Pageable pageable) {
    return ResponseEntity.ok(ventaService.listarPendientes(pageable));
  }

  @PostMapping("/{id}/aprobar")
  @PreAuthorize("hasRole('BACKOFFICE')")
  public ResponseEntity<VentaResponse> aprobar(
          @PathVariable Long id,
          @AuthenticationPrincipal UsuarioPrincipal usuarioPrincipal) {
    return ResponseEntity.ok(ventaService.aprobar(id, usuarioPrincipal.getId()));
  }

  @PostMapping("/{id}/rechazar")
  @PreAuthorize("hasRole('BACKOFFICE')")
  public ResponseEntity<VentaResponse> rechazar(
          @PathVariable Long id,
          @AuthenticationPrincipal UsuarioPrincipal usuarioPrincipal,
          @Valid @RequestBody RechazarVentaRequest request) {
    return ResponseEntity.ok(
            ventaService.rechazar(id, usuarioPrincipal.getId(), request)
    );
  }
}
