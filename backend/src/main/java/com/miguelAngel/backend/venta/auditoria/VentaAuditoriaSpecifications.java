package com.miguelAngel.backend.venta.auditoria;

import com.miguelAngel.backend.venta.EstadoVenta;
import com.miguelAngel.backend.venta.auditoria.dto.FiltroAuditoriaVentas;
import jakarta.persistence.criteria.JoinType;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;
import java.util.Locale;

public final class VentaAuditoriaSpecifications {

  private VentaAuditoriaSpecifications() {
  }

  public static Specification<VentaAuditoria> conFiltros(FiltroAuditoriaVentas filtro) {
    Specification<VentaAuditoria> specification = Specification.unrestricted();

    if (filtro.desde() != null) {
      specification = specification.and(fechaDesde(filtro.desde().atStartOfDay()));
    }
    if (filtro.hasta() != null) {
      specification = specification.and(fechaAntesDe(filtro.hasta().plusDays(1).atStartOfDay()));
    }
    if (filtro.resultado() != null) {
      specification = specification.and(resultado(filtro.resultado()));
    }
    if (tieneTexto(filtro.operador())) {
      specification = specification.and(operadorContiene(filtro.operador().trim()));
    }
    if (tieneTexto(filtro.codigoLlamada())) {
      specification = specification.and(codigoLlamadaContiene(filtro.codigoLlamada().trim()));
    }
    return specification;
  }

  public static Specification<VentaAuditoria> resultado(EstadoVenta estado) {
    return (root, query, criteriaBuilder) ->
            criteriaBuilder.equal(root.get("estadoNuevo"), estado);
  }

  private static Specification<VentaAuditoria> fechaDesde(LocalDateTime desde) {
    return (root, query, criteriaBuilder) ->
            criteriaBuilder.greaterThanOrEqualTo(root.get("fecha"), desde);
  }

  private static Specification<VentaAuditoria> fechaAntesDe(LocalDateTime hastaExclusiva) {
    return (root, query, criteriaBuilder) ->
            criteriaBuilder.lessThan(root.get("fecha"), hastaExclusiva);
  }

  private static Specification<VentaAuditoria> operadorContiene(String operador) {
    String patron = "%" + operador.toLowerCase(Locale.ROOT) + "%";
    return (root, query, criteriaBuilder) -> criteriaBuilder.like(
            criteriaBuilder.lower(root.join("usuario", JoinType.INNER).get("username")),
            patron
    );
  }

  private static Specification<VentaAuditoria> codigoLlamadaContiene(String codigo) {
    String patron = "%" + codigo.toLowerCase(Locale.ROOT) + "%";
    return (root, query, criteriaBuilder) -> criteriaBuilder.like(
            criteriaBuilder.lower(root.join("venta", JoinType.INNER).get("codigoLlamada")),
            patron
    );
  }

  private static boolean tieneTexto(String valor) {
    return valor != null && !valor.isBlank();
  }
}
