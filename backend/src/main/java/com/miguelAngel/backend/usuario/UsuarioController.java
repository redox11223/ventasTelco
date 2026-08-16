package com.miguelAngel.backend.usuario;

import com.miguelAngel.backend.security.UsuarioPrincipal;
import com.miguelAngel.backend.usuario.dto.AgenteEquipoResponse;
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
public class UsuarioController {

  private final UsuarioService usuarioService;

  @GetMapping("/equipo")
  @PreAuthorize("hasRole('SUPERVISOR')")
  public ResponseEntity<List<AgenteEquipoResponse>> listarEquipo(
          @AuthenticationPrincipal UsuarioPrincipal usuarioPrincipal) {
    return ResponseEntity.ok(
            usuarioService.listarAgentesDelEquipo(usuarioPrincipal.getId())
    );
  }
}
