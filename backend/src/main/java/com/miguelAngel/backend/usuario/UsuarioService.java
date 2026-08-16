package com.miguelAngel.backend.usuario;

import com.miguelAngel.backend.usuario.dto.AgenteEquipoResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UsuarioService {

  private final UsuarioRepo usuarioRepo;

  @Transactional(readOnly = true)
  public List<AgenteEquipoResponse> listarAgentesDelEquipo(Long supervisorId) {
    return usuarioRepo
            .findBySupervisor_IdAndRolAndActivoTrueOrderByUsernameAsc(
                    supervisorId,
                    Rol.AGENTE
            )
            .stream()
            .map(usuario -> new AgenteEquipoResponse(
                    usuario.getId(),
                    usuario.getUsername()
            ))
            .toList();
  }
}
