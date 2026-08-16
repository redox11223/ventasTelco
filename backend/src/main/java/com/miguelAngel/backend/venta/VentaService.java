package com.miguelAngel.backend.venta;

import com.miguelAngel.backend.venta.dto.FiltroMisVentas;
import com.miguelAngel.backend.venta.dto.VentaResponse;
import com.miguelAngel.backend.venta.mapper.VentaMapper;
import com.miguelAngel.backend.venta.specification.VentaSpecifications;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class VentaService {

  private final VentaRepo ventaRepo;
  private final VentaMapper ventaMapper;

  @Transactional(readOnly = true)
  public Page<VentaResponse> listarMisVentas(Long agenteId, FiltroMisVentas filtro, Pageable pageable){
    Specification<Venta> specification=construirSpecification(agenteId, filtro);
    return ventaRepo.findAll(specification, pageable).map(ventaMapper::toResponse);
  }



  private Specification<Venta> construirSpecification(Long agenteId, FiltroMisVentas filtro) {
    Specification<Venta> specification =
            VentaSpecifications.perteneceAlAgente(agenteId);

    if (filtro.estado() != null) {
      specification = specification.and(
              VentaSpecifications.tieneEstado(filtro.estado())
      );
    }

    if (filtro.desde() != null) {
      specification = specification.and(
              VentaSpecifications.registradaDesde(
                      filtro.desde().atStartOfDay())
      );
    }

    if (filtro.hasta() != null) {
      specification = specification.and(
              VentaSpecifications.registradaAntesDe(
                      filtro.hasta().plusDays(1).atStartOfDay())
      );
    }

    return specification;
  }
}
