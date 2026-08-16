package com.miguelAngel.backend.venta.specification;

import com.miguelAngel.backend.venta.EstadoVenta;
import com.miguelAngel.backend.venta.Venta;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;

public final class VentaSpecifications {
  private VentaSpecifications(){}

  public static Specification<Venta> perteneceAlAgente(Long agenteId){
    return (root, query, criteriaBuilder) ->
            criteriaBuilder.equal(root.get("agente").get("id"),agenteId);
  }

  public static Specification<Venta> perteneceAlEquipo(Long supervisorId) {
    return (root, query, criteriaBuilder) ->
            criteriaBuilder.equal(
                    root.get("agente").get("supervisor").get("id"),
                    supervisorId
            );
  }
  public static Specification<Venta> tieneEstado(EstadoVenta estado){
    return (root, query, criteriaBuilder) ->
            criteriaBuilder.equal(root.get("estado"),estado);
  }

  public static Specification<Venta> registradaDesde(LocalDateTime desde){
    return (root, query, criteriaBuilder) ->
            criteriaBuilder.greaterThanOrEqualTo(root.get("fechaRegistro"),desde);
  }

  public static Specification<Venta> registradaAntesDe(LocalDateTime antes){
    return (root, query, criteriaBuilder) ->
            criteriaBuilder.lessThan(root.get("fechaRegistro"),antes);
  }
}
