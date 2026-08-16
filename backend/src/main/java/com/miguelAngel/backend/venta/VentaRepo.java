package com.miguelAngel.backend.venta;

import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public interface VentaRepo extends JpaRepository<Venta,Long>, JpaSpecificationExecutor<Venta> {
  boolean existsByCodigoLlamada(String codigoLlamada);

  Page<Venta> findByEstado(EstadoVenta estado, Pageable pageable);

  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("SELECT v FROM Venta v WHERE v.id = :id")
  Optional<Venta> findByIdForUpdate(@Param("id") Long id);

  @Query("""
      SELECT v.estado AS estado, COUNT(v) AS cantidad
      FROM Venta v
      WHERE v.agente.supervisor.id = :supervisorId
        AND v.fechaRegistro >= :desde
        AND v.fechaRegistro < :hasta
      GROUP BY v.estado
      """)
  List<ConteoEstadoProjection> contarPorEstadoDelEquipo(
          @Param("supervisorId") Long supervisorId,
          @Param("desde") LocalDateTime desde,
          @Param("hasta") LocalDateTime hasta
  );

  @Query("""
      SELECT COALESCE(SUM(v.monto), 0)
      FROM Venta v
      WHERE v.agente.supervisor.id = :supervisorId
        AND v.estado = com.miguelAngel.backend.venta.EstadoVenta.APROBADA
        AND v.fechaRegistro >= :desde
        AND v.fechaRegistro < :hasta
      """)
  BigDecimal sumarMontoAprobadoDelEquipo(
          @Param("supervisorId") Long supervisorId,
          @Param("desde") LocalDateTime desde,
          @Param("hasta") LocalDateTime hasta
  );

  @Query(value = """
      SELECT CAST(v.fecha_registro AS date) AS fecha,
             COUNT(*) AS cantidad,
             COALESCE(SUM(v.monto), 0) AS monto
      FROM ventas v
      JOIN usuarios a ON a.id = v.agente_id
      WHERE a.supervisor_id = :supervisorId
        AND v.fecha_registro >= :desde
        AND v.fecha_registro < :hasta
      GROUP BY CAST(v.fecha_registro AS date)
      ORDER BY fecha
      """, nativeQuery = true)
  List<VentasPorDiaProjection> agruparVentasPorDiaDelEquipo(
          @Param("supervisorId") Long supervisorId,
          @Param("desde") LocalDateTime desde,
          @Param("hasta") LocalDateTime hasta
  );
}
