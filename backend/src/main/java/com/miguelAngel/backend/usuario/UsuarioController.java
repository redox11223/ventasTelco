package com.miguelAngel.backend.usuario;

import com.miguelAngel.backend.common.ErrorResponse;
import com.miguelAngel.backend.config.OpenApiConfig;
import com.miguelAngel.backend.security.UsuarioPrincipal;
import com.miguelAngel.backend.usuario.dto.AgenteEquipoResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/usuarios")
@Tag(name = "Usuarios", description = "Consultas de usuarios y equipos")
@SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME)
@ApiResponses({
        @ApiResponse(responseCode = "401", description = "JWT ausente o inválido",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "403", description = "Rol no autorizado",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
})
public class UsuarioController {

  private final UsuarioService usuarioService;

  @GetMapping("/equipo")
  @PreAuthorize("hasRole('SUPERVISOR')")
  @Operation(summary = "Listar agentes del equipo", description = "Disponible para SUPERVISOR. Devuelve los agentes activos asignados al usuario autenticado.")
  @ApiResponse(responseCode = "200", description = "Agentes activos del equipo")
  public ResponseEntity<List<AgenteEquipoResponse>> listarEquipo(
          @AuthenticationPrincipal UsuarioPrincipal usuarioPrincipal) {
    return ResponseEntity.ok(
            usuarioService.listarAgentesDelEquipo(usuarioPrincipal.getId())
    );
  }
}
