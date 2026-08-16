package com.miguelAngel.backend.venta;

import com.miguelAngel.backend.common.BaseEntity;
import com.miguelAngel.backend.usuario.Usuario;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Getter @Setter
@NoArgsConstructor
@Table(name = "ventas")
public class Venta extends BaseEntity {
  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "agente_id", nullable = false)
  private Usuario agente;

  @Column(name = "dni_cliente", nullable = false, length = 11)
  private String dniCliente;

  @Column(name = "nombre_cliente", nullable = false, length = 150)
  private String nombreCliente;

  @Column(name = "telefono_cliente", nullable = false, length = 9)
  private String telefonoCliente;

  @Column(name = "direccion_cliente", nullable = false, length = 255)
  private String direccionCliente;

  @Column(name = "plan_actual", nullable = false, length = 50)
  private String planActual;

  @Column(name = "plan_nuevo", nullable = false, length = 50)
  private String planNuevo;

  @Column(name = "codigo_llamada", nullable = false, unique = true, length = 50)
  private String codigoLlamada;

  @Column(nullable = false, length = 30)
  private String producto;

  @Column(nullable = false, precision = 10, scale = 2)
  private BigDecimal monto;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 15)
  private EstadoVenta estado=EstadoVenta.PENDIENTE;

  @Column(name = "motivo_rechazo", length = 255)
  private String motivoRechazo;

  @Column(name = "fecha_registro", nullable = false)
  private LocalDateTime fechaRegistro;

  @Column(name = "fecha_validacion")
  private LocalDateTime fechaValidacion;
}
