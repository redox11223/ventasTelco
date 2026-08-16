package com.miguelAngel.backend.venta.mapper;

import com.miguelAngel.backend.venta.Venta;
import com.miguelAngel.backend.venta.dto.VentaResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface VentaMapper {
  @Mapping(source = "agente.id", target = "agenteId")
  @Mapping(source = "agente.username", target = "agenteUsername")
  VentaResponse toResponse(Venta venta);
}
