package com.miguelAngel.backend.usuario;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.List;

public interface UsuarioRepo extends JpaRepository<Usuario, Long> {
  Optional<Usuario> findByUsername(String username);

  List<Usuario> findBySupervisor_IdAndRolAndActivoTrueOrderByUsernameAsc(
          Long supervisorId,
          Rol rol
  );
}
