package com.miguelAngel.backend.venta;

import com.miguelAngel.backend.security.UsuarioPrincipal;
import com.miguelAngel.backend.venta.dto.FiltroMisVentas;
import com.miguelAngel.backend.venta.dto.VentaResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/ventas")
public class VentaController {
  private final VentaService ventaService;

  @GetMapping("/mis-ventas")
  public ResponseEntity<Page<VentaResponse>> listarMisVentas(@AuthenticationPrincipal UsuarioPrincipal usuarioPrincipal
          , @Valid @ModelAttribute FiltroMisVentas filtro
          , @PageableDefault(size = 20, sort = "fechaRegistro", direction = Sort.Direction.DESC) Pageable pageable) {
    var page = ventaService.listarMisVentas(usuarioPrincipal.getId(), filtro, pageable);
    return ResponseEntity.ok(page);
  }
}
