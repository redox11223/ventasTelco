package com.miguelAngel.backend.venta.auditoria;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

public interface VentaAuditoriaRepo extends JpaRepository<VentaAuditoria, Long>, JpaSpecificationExecutor<VentaAuditoria> {

  @Override
  @EntityGraph(attributePaths = {"venta", "venta.agente", "usuario"})
  Page<VentaAuditoria> findAll(Specification<VentaAuditoria> specification, Pageable pageable);
}
