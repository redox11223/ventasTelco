package com.miguelAngel.backend.reporte;

import com.miguelAngel.backend.common.ErrorResponse;
import com.miguelAngel.backend.config.OpenApiConfig;
import com.miguelAngel.backend.reporte.dto.FiltroResumen;
import com.miguelAngel.backend.reporte.dto.ResumenVentasResponse;
import com.miguelAngel.backend.security.UsuarioPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/reportes")
@Tag(name = "Reportes", description = "Indicadores de ventas del equipo")
@SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME)
@ApiResponses({
        @ApiResponse(responseCode = "400", description = "Rango de fechas inválido",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "401", description = "JWT ausente o inválido",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "403", description = "Rol no autorizado",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
})
public class ReporteController {

  private final ReporteService reporteService;

  @GetMapping("/resumen")
  @PreAuthorize("hasRole('SUPERVISOR')")
  @Operation(summary = "Obtener resumen de ventas", description = "Disponible para SUPERVISOR. Consolida estados y montos del equipo dentro de un rango de fechas.")
  @ApiResponse(responseCode = "200", description = "Resumen de ventas del equipo")
  public ResponseEntity<ResumenVentasResponse> obtenerResumen(
          @AuthenticationPrincipal UsuarioPrincipal usuarioPrincipal,
          @ParameterObject @Valid @ModelAttribute FiltroResumen filtro) {
    return ResponseEntity.ok(
            reporteService.obtenerResumen(usuarioPrincipal.getId(), filtro)
    );
  }
}
