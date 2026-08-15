package com.miguelAngel.backend.security;
import com.miguelAngel.backend.usuario.Usuario;
import com.miguelAngel.backend.usuario.UsuarioRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Service
public class UsuarioDetailsService implements UserDetailsService {

  private final UsuarioRepo usuarioRepo;

  @Override
  public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
    Usuario usuario=usuarioRepo.findByUsername(username)
            .orElseThrow(() -> new UsernameNotFoundException("User not found"));
    return new UsuarioPrincipal(usuario);
  }
}
