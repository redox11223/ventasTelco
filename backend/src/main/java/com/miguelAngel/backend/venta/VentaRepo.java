package com.miguelAngel.backend.venta;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface VentaRepo extends JpaRepository<Venta,Long>, JpaSpecificationExecutor<Venta> {
  boolean existsByCodigoLlamada(String codigoLlamada);
}
