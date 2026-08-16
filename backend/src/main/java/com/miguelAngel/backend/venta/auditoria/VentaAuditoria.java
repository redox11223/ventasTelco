package com.miguelAngel.backend.venta.auditoria;

import com.miguelAngel.backend.usuario.Usuario;
import com.miguelAngel.backend.venta.EstadoVenta;
import com.miguelAngel.backend.venta.Venta;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "venta_auditoria")
@Getter
@Setter
@NoArgsConstructor
public class VentaAuditoria {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "venta_id", nullable = false)
  private Venta venta;

  @Enumerated(EnumType.STRING)
  @Column(name = "estado_anterior", nullable = false, length = 15)
  private EstadoVenta estadoAnterior;

  @Enumerated(EnumType.STRING)
  @Column(name = "estado_nuevo", nullable = false, length = 15)
  private EstadoVenta estadoNuevo;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "usuario_id", nullable = false)
  private Usuario usuario;

  @Column(length = 255)
  private String motivo;

  @Column(nullable = false)
  private LocalDateTime fecha;
}
