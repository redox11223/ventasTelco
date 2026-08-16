package com.miguelAngel.backend.venta;

import com.miguelAngel.backend.exception.EstadoVentaInvalidoException;
import com.miguelAngel.backend.exception.VentaNoEncontradaException;
import com.miguelAngel.backend.usuario.Usuario;
import com.miguelAngel.backend.usuario.UsuarioRepo;
import com.miguelAngel.backend.venta.auditoria.VentaAuditoria;
import com.miguelAngel.backend.venta.auditoria.VentaAuditoriaRepo;
import com.miguelAngel.backend.venta.dto.CrearVentaRequest;
import com.miguelAngel.backend.venta.dto.FiltroMisVentas;
import com.miguelAngel.backend.venta.dto.FiltroVentasEquipo;
import com.miguelAngel.backend.venta.dto.RechazarVentaRequest;
import com.miguelAngel.backend.venta.dto.VentaResponse;
import com.miguelAngel.backend.venta.mapper.VentaMapper;
import com.miguelAngel.backend.venta.specification.VentaSpecifications;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Locale;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class VentaService {

  private static final String PRODUCTO_FIJA_HOGAR = "FIJA_HOGAR";
  private static final String PREFIJO_CODIGO_LLAMADA = "CALL-";

  private final VentaRepo ventaRepo;
  private final VentaMapper ventaMapper;
  private final UsuarioRepo usuarioRepo;
  private final VentaAuditoriaRepo ventaAuditoriaRepo;

  @Transactional
  public VentaResponse crear(Long agenteId, CrearVentaRequest request) {
    Usuario agente = usuarioRepo.getReferenceById(agenteId);

    Venta venta = new Venta();
    venta.setAgente(agente);
    venta.setDniCliente(request.dniCliente());
    venta.setNombreCliente(request.nombreCliente());
    venta.setTelefonoCliente(request.telefonoCliente());
    venta.setDireccionCliente(request.direccionCliente());
    venta.setPlanActual(request.planActual().getEtiqueta());
    venta.setPlanNuevo(request.planNuevo().getEtiqueta());
    venta.setCodigoLlamada(generarCodigoLlamada());
    venta.setProducto(PRODUCTO_FIJA_HOGAR);
    venta.setMonto(request.monto());
    venta.setEstado(EstadoVenta.PENDIENTE);
    venta.setFechaRegistro(LocalDateTime.now());
    venta.setFechaValidacion(null);
    venta.setMotivoRechazo(null);

    return ventaMapper.toResponse(ventaRepo.save(venta));
  }

  private String generarCodigoLlamada() {
    String identificador = UUID.randomUUID()
            .toString()
            .replace("-", "")
            .substring(0, 12)
            .toUpperCase(Locale.ROOT);
    return PREFIJO_CODIGO_LLAMADA + identificador;
  }

  @Transactional(readOnly = true)
  public Page<VentaResponse> listarMisVentas(Long agenteId, FiltroMisVentas filtro, Pageable pageable){
    Specification<Venta> specification=construirSpecification(agenteId, filtro);
    return ventaRepo.findAll(specification, pageable).map(ventaMapper::toResponse);
  }

  @Transactional(readOnly = true)
  public Page<VentaResponse> listarEquipo(
          Long supervisorId,
          FiltroVentasEquipo filtro,
          Pageable pageable) {
    Specification<Venta> specification =
            construirSpecificationEquipo(supervisorId, filtro);
    return ventaRepo.findAll(specification, pageable).map(ventaMapper::toResponse);
  }

  @Transactional(readOnly = true)
  public Page<VentaResponse> listarPendientes(Pageable pageable) {
    return ventaRepo.findByEstado(EstadoVenta.PENDIENTE, pageable)
            .map(ventaMapper::toResponse);
  }

  @Transactional
  public VentaResponse aprobar(Long ventaId, Long backofficeId) {
    Venta venta = buscarParaValidacion(ventaId);
    validarEstadoPendiente(venta);

    LocalDateTime ahora = LocalDateTime.now();
    venta.setEstado(EstadoVenta.APROBADA);
    venta.setFechaValidacion(ahora);
    venta.setMotivoRechazo(null);

    registrarAuditoria(
            venta,
            backofficeId,
            EstadoVenta.PENDIENTE,
            EstadoVenta.APROBADA,
            null,
            ahora
    );

    return ventaMapper.toResponse(venta);
  }

  @Transactional
  public VentaResponse rechazar(
          Long ventaId,
          Long backofficeId,
          RechazarVentaRequest request) {
    Venta venta = buscarParaValidacion(ventaId);
    validarEstadoPendiente(venta);

    LocalDateTime ahora = LocalDateTime.now();
    String motivo = request.motivoRechazo().trim();
    venta.setEstado(EstadoVenta.RECHAZADA);
    venta.setFechaValidacion(ahora);
    venta.setMotivoRechazo(motivo);

    registrarAuditoria(
            venta,
            backofficeId,
            EstadoVenta.PENDIENTE,
            EstadoVenta.RECHAZADA,
            motivo,
            ahora
    );

    return ventaMapper.toResponse(venta);
  }

  private Venta buscarParaValidacion(Long ventaId) {
    return ventaRepo.findByIdForUpdate(ventaId)
            .orElseThrow(() -> new VentaNoEncontradaException("La venta no existe"));
  }

  private void validarEstadoPendiente(Venta venta) {
    if (venta.getEstado() != EstadoVenta.PENDIENTE) {
      throw new EstadoVentaInvalidoException(
              "La venta ya fue aprobada o rechazada"
      );
    }
  }

  private void registrarAuditoria(
          Venta venta,
          Long usuarioId,
          EstadoVenta estadoAnterior,
          EstadoVenta estadoNuevo,
          String motivo,
          LocalDateTime fecha) {
    Usuario usuario = usuarioRepo.getReferenceById(usuarioId);
    VentaAuditoria auditoria = new VentaAuditoria();
    auditoria.setVenta(venta);
    auditoria.setEstadoAnterior(estadoAnterior);
    auditoria.setEstadoNuevo(estadoNuevo);
    auditoria.setUsuario(usuario);
    auditoria.setMotivo(motivo);
    auditoria.setFecha(fecha);
    ventaAuditoriaRepo.save(auditoria);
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

  private Specification<Venta> construirSpecificationEquipo(
          Long supervisorId,
          FiltroVentasEquipo filtro) {
    Specification<Venta> specification =
            VentaSpecifications.perteneceAlEquipo(supervisorId);

    if (filtro.agenteId() != null) {
      specification = specification.and(
              VentaSpecifications.perteneceAlAgente(filtro.agenteId())
      );
    }

    if (filtro.estado() != null) {
      specification = specification.and(
              VentaSpecifications.tieneEstado(filtro.estado())
      );
    }

    if (filtro.desde() != null) {
      specification = specification.and(
              VentaSpecifications.registradaDesde(filtro.desde().atStartOfDay())
      );
    }

    if (filtro.hasta() != null) {
      specification = specification.and(
              VentaSpecifications.registradaAntesDe(
                      filtro.hasta().plusDays(1).atStartOfDay()
              )
      );
    }

    return specification;
  }
}
