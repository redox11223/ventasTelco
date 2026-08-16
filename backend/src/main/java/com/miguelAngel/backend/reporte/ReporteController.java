package com.miguelAngel.backend.reporte;

import com.miguelAngel.backend.reporte.dto.FiltroResumen;
import com.miguelAngel.backend.reporte.dto.ResumenVentasResponse;
import com.miguelAngel.backend.security.UsuarioPrincipal;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/reportes")
public class ReporteController {

  private final ReporteService reporteService;

  @GetMapping("/resumen")
  @PreAuthorize("hasRole('SUPERVISOR')")
  public ResponseEntity<ResumenVentasResponse> obtenerResumen(
          @AuthenticationPrincipal UsuarioPrincipal usuarioPrincipal,
          @Valid @ModelAttribute FiltroResumen filtro) {
    return ResponseEntity.ok(
            reporteService.obtenerResumen(usuarioPrincipal.getId(), filtro)
    );
  }
}
