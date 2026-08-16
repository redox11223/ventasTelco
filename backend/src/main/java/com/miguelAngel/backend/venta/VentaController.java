package com.miguelAngel.backend.venta;

import com.miguelAngel.backend.common.ErrorResponse;
import com.miguelAngel.backend.config.OpenApiConfig;
import com.miguelAngel.backend.security.UsuarioPrincipal;
import com.miguelAngel.backend.venta.dto.CrearVentaRequest;
import com.miguelAngel.backend.venta.dto.FiltroMisVentas;
import com.miguelAngel.backend.venta.dto.FiltroVentasEquipo;
import com.miguelAngel.backend.venta.dto.RechazarVentaRequest;
import com.miguelAngel.backend.venta.dto.VentaResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/ventas")
@Tag(name = "Ventas", description = "Registro, consulta y procesamiento de ventas")
@SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME)
@ApiResponses({
        @ApiResponse(responseCode = "400", description = "Parámetros o cuerpo de solicitud inválidos",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "401", description = "JWT ausente o inválido",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "403", description = "Rol no autorizado",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
})
public class VentaController {
  private final VentaService ventaService;

  @PostMapping
  @PreAuthorize("hasRole('AGENTE')")
  @Operation(summary = "Registrar una venta", description = "Disponible para AGENTE. La venta se registra inicialmente como PENDIENTE.")
  @ApiResponses({
          @ApiResponse(responseCode = "201", description = "Venta registrada")
  })
  public ResponseEntity<VentaResponse> crearVenta(
          @AuthenticationPrincipal UsuarioPrincipal usuarioPrincipal,
          @Valid @RequestBody CrearVentaRequest request) {
    VentaResponse response = ventaService.crear(usuarioPrincipal.getId(), request);
    return ResponseEntity.status(HttpStatus.CREATED).body(response);
  }

  @GetMapping("/mis-ventas")
  @PreAuthorize("hasRole('AGENTE')")
  @Operation(summary = "Listar mis ventas", description = "Disponible para AGENTE. Admite filtros por estado y rango de fechas.")
  @ApiResponse(responseCode = "200", description = "Página de ventas del agente")
  public ResponseEntity<Page<VentaResponse>> listarMisVentas(
          @AuthenticationPrincipal UsuarioPrincipal usuarioPrincipal,
          @ParameterObject @Valid @ModelAttribute FiltroMisVentas filtro,
          @ParameterObject
          @PageableDefault(size = 20, sort = "fechaRegistro", direction = Sort.Direction.DESC)
          Pageable pageable) {
    var page = ventaService.listarMisVentas(usuarioPrincipal.getId(), filtro, pageable);
    return ResponseEntity.ok(page);
  }

  @GetMapping("/equipo")
  @PreAuthorize("hasRole('SUPERVISOR')")
  @Operation(summary = "Listar ventas del equipo", description = "Disponible para SUPERVISOR. Solo incluye agentes asignados al supervisor autenticado.")
  @ApiResponse(responseCode = "200", description = "Página de ventas del equipo")
  public ResponseEntity<Page<VentaResponse>> listarEquipo(
          @AuthenticationPrincipal UsuarioPrincipal usuarioPrincipal,
          @ParameterObject @Valid @ModelAttribute FiltroVentasEquipo filtro,
          @ParameterObject
          @PageableDefault(size = 20, sort = "fechaRegistro", direction = Sort.Direction.DESC)
          Pageable pageable) {
    return ResponseEntity.ok(
            ventaService.listarEquipo(usuarioPrincipal.getId(), filtro, pageable)
    );
  }

  @GetMapping("/pendientes")
  @PreAuthorize("hasRole('BACKOFFICE')")
  @Operation(summary = "Listar ventas pendientes", description = "Disponible para BACKOFFICE.")
  @ApiResponse(responseCode = "200", description = "Página de ventas pendientes")
  public ResponseEntity<Page<VentaResponse>> listarPendientes(
          @ParameterObject
          @PageableDefault(size = 20, sort = "fechaRegistro", direction = Sort.Direction.ASC)
          Pageable pageable) {
    return ResponseEntity.ok(ventaService.listarPendientes(pageable));
  }

  @PostMapping("/{id}/aprobar")
  @PreAuthorize("hasRole('BACKOFFICE')")
  @Operation(summary = "Aprobar una venta", description = "Disponible para BACKOFFICE. Registra la decisión en la auditoría.")
  @ApiResponses({
          @ApiResponse(responseCode = "200", description = "Venta aprobada"),
          @ApiResponse(responseCode = "404", description = "Venta no encontrada",
                  content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
          @ApiResponse(responseCode = "409", description = "La venta ya fue procesada",
                  content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
  })
  public ResponseEntity<VentaResponse> aprobar(
          @PathVariable Long id,
          @AuthenticationPrincipal UsuarioPrincipal usuarioPrincipal) {
    return ResponseEntity.ok(ventaService.aprobar(id, usuarioPrincipal.getId()));
  }

  @PostMapping("/{id}/rechazar")
  @PreAuthorize("hasRole('BACKOFFICE')")
  @Operation(summary = "Rechazar una venta", description = "Disponible para BACKOFFICE. Requiere un motivo y registra la decisión en la auditoría.")
  @ApiResponses({
          @ApiResponse(responseCode = "200", description = "Venta rechazada"),
          @ApiResponse(responseCode = "404", description = "Venta no encontrada",
                  content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
          @ApiResponse(responseCode = "409", description = "La venta ya fue procesada",
                  content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
  })
  public ResponseEntity<VentaResponse> rechazar(
          @PathVariable Long id,
          @AuthenticationPrincipal UsuarioPrincipal usuarioPrincipal,
          @Valid @RequestBody RechazarVentaRequest request) {
    return ResponseEntity.ok(
            ventaService.rechazar(id, usuarioPrincipal.getId(), request)
    );
  }
}
