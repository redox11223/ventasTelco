package com.miguelAngel.backend.venta.auditoria;

import com.miguelAngel.backend.venta.auditoria.dto.AuditoriaVentaResponse;
import com.miguelAngel.backend.venta.auditoria.dto.FiltroAuditoriaVentas;
import com.miguelAngel.backend.venta.auditoria.dto.ResumenAuditoriaResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/auditorias/ventas")
@PreAuthorize("hasRole('ADMIN')")
public class VentaAuditoriaController {

  private final VentaAuditoriaService auditoriaService;

  @GetMapping
  public ResponseEntity<Page<AuditoriaVentaResponse>> listar(
          @Valid @ModelAttribute FiltroAuditoriaVentas filtro,
          @PageableDefault(size = 20, sort = "fecha", direction = Sort.Direction.DESC)
          Pageable pageable) {
    return ResponseEntity.ok(auditoriaService.listar(filtro, pageable));
  }

  @GetMapping("/resumen")
  public ResponseEntity<ResumenAuditoriaResponse> obtenerResumen(
          @Valid @ModelAttribute FiltroAuditoriaVentas filtro) {
    return ResponseEntity.ok(auditoriaService.obtenerResumen(filtro));
  }
}
