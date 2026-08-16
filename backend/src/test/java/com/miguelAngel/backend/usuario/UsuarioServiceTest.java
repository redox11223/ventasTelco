package com.miguelAngel.backend.usuario;

import com.miguelAngel.backend.usuario.dto.AgenteEquipoResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.mock;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

  @Mock
  private UsuarioRepo usuarioRepo;

  @InjectMocks
  private UsuarioService usuarioService;

  @Test
  void listarAgentesDelEquipoDevuelveSoloDatosPublicos() {
    Usuario agente = mock(Usuario.class);
    when(agente.getId()).thenReturn(7L);
    when(agente.getUsername()).thenReturn("agente1");

    when(usuarioRepo.findBySupervisor_IdAndRolAndActivoTrueOrderByUsernameAsc(
            4L,
            Rol.AGENTE
    )).thenReturn(List.of(agente));

    List<AgenteEquipoResponse> resultado =
            usuarioService.listarAgentesDelEquipo(4L);

    assertEquals(List.of(new AgenteEquipoResponse(7L, "agente1")), resultado);
    verify(usuarioRepo).findBySupervisor_IdAndRolAndActivoTrueOrderByUsernameAsc(
            4L,
            Rol.AGENTE
    );
  }
}
