package com.miguelAngel.backend.venta.auditoria;

import com.miguelAngel.backend.venta.EstadoVenta;
import com.miguelAngel.backend.venta.auditoria.dto.AuditoriaVentaResponse;
import com.miguelAngel.backend.venta.auditoria.dto.FiltroAuditoriaVentas;
import com.miguelAngel.backend.venta.auditoria.dto.ResumenAuditoriaResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
@RequiredArgsConstructor
public class VentaAuditoriaService {

  private final VentaAuditoriaRepo auditoriaRepo;

  @Transactional(readOnly = true)
  public Page<AuditoriaVentaResponse> listar(
          FiltroAuditoriaVentas filtro,
          Pageable pageable) {
    Specification<VentaAuditoria> specification =
            VentaAuditoriaSpecifications.conFiltros(filtro);
    return auditoriaRepo.findAll(specification, pageable).map(this::toResponse);
  }

  @Transactional(readOnly = true)
  public ResumenAuditoriaResponse obtenerResumen(FiltroAuditoriaVentas filtro) {
    Specification<VentaAuditoria> filtros = VentaAuditoriaSpecifications.conFiltros(filtro);
    long total = auditoriaRepo.count(filtros);
    long aprobadas = auditoriaRepo.count(
            filtros.and(VentaAuditoriaSpecifications.resultado(EstadoVenta.APROBADA))
    );
    long rechazadas = auditoriaRepo.count(
            filtros.and(VentaAuditoriaSpecifications.resultado(EstadoVenta.RECHAZADA))
    );
    BigDecimal porcentaje = total == 0
            ? BigDecimal.ZERO
            : BigDecimal.valueOf(aprobadas)
                    .multiply(BigDecimal.valueOf(100))
                    .divide(BigDecimal.valueOf(total), 2, RoundingMode.HALF_UP);

    return new ResumenAuditoriaResponse(total, aprobadas, rechazadas, porcentaje);
  }

  private AuditoriaVentaResponse toResponse(VentaAuditoria auditoria) {
    return new AuditoriaVentaResponse(
            auditoria.getId(),
            auditoria.getVenta().getId(),
            auditoria.getVenta().getCodigoLlamada(),
            auditoria.getVenta().getNombreCliente(),
            auditoria.getVenta().getAgente().getUsername(),
            auditoria.getEstadoAnterior(),
            auditoria.getEstadoNuevo(),
            auditoria.getMotivo(),
            auditoria.getUsuario().getId(),
            auditoria.getUsuario().getUsername(),
            auditoria.getFecha()
    );
  }
}
