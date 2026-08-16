package com.miguelAngel.backend.venta.auditoria;

import com.miguelAngel.backend.common.ErrorResponse;
import com.miguelAngel.backend.config.OpenApiConfig;
import com.miguelAngel.backend.venta.auditoria.dto.AuditoriaVentaResponse;
import com.miguelAngel.backend.venta.auditoria.dto.FiltroAuditoriaVentas;
import com.miguelAngel.backend.venta.auditoria.dto.ResumenAuditoriaResponse;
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
import org.springframework.http.ResponseEntity;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/auditorias/ventas")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Auditoría", description = "Trazabilidad de decisiones sobre ventas")
@SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME)
@ApiResponses({
        @ApiResponse(responseCode = "400", description = "Filtros inválidos",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "401", description = "JWT ausente o inválido",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "403", description = "Rol no autorizado",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
})
public class VentaAuditoriaController {

  private final VentaAuditoriaService auditoriaService;

  @GetMapping
  @Operation(summary = "Listar auditorías", description = "Disponible para ADMIN. Admite filtros por fecha, resultado, operador y código de llamada.")
  @ApiResponse(responseCode = "200", description = "Página de eventos de auditoría")
  public ResponseEntity<Page<AuditoriaVentaResponse>> listar(
          @ParameterObject @Valid @ModelAttribute FiltroAuditoriaVentas filtro,
          @ParameterObject
          @PageableDefault(size = 20, sort = "fecha", direction = Sort.Direction.DESC)
          Pageable pageable) {
    return ResponseEntity.ok(auditoriaService.listar(filtro, pageable));
  }

  @GetMapping("/resumen")
  @Operation(summary = "Obtener resumen de auditoría", description = "Disponible para ADMIN. Devuelve totales procesados y porcentaje de aprobación.")
  @ApiResponse(responseCode = "200", description = "Resumen de decisiones auditadas")
  public ResponseEntity<ResumenAuditoriaResponse> obtenerResumen(
          @ParameterObject @Valid @ModelAttribute FiltroAuditoriaVentas filtro) {
    return ResponseEntity.ok(auditoriaService.obtenerResumen(filtro));
  }
}
