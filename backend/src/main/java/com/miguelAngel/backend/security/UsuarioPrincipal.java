package com.miguelAngel.backend.security;

import com.miguelAngel.backend.usuario.Rol;
import com.miguelAngel.backend.usuario.Usuario;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

@RequiredArgsConstructor
public class UsuarioPrincipal implements UserDetails {

  private final Usuario usuario;

  public Long getId() {
    return usuario.getId();
  }

  public Rol getRol() {
    return usuario.getRol();
  }

  public Long getSupervisorId() {
    return usuario.getSupervisor() != null ? usuario.getSupervisor().getId() : null;
  }

  @Override
  public Collection<? extends GrantedAuthority> getAuthorities() {
    return List.of(new SimpleGrantedAuthority("ROLE_" + usuario.getRol().name()));
  }

  @Override
  public String getPassword() {
    return usuario.getPasswordHash();
  }

  @Override
  public String getUsername() {
    return usuario.getUsername();
  }

  @Override
  public boolean isAccountNonExpired() {
    return UserDetails.super.isAccountNonExpired();
  }

  @Override
  public boolean isAccountNonLocked() {
    return UserDetails.super.isAccountNonLocked();
  }

  @Override
  public boolean isCredentialsNonExpired() {
    return UserDetails.super.isCredentialsNonExpired();
  }

  @Override
  public boolean isEnabled() {
    return usuario.isActivo();
  }
}
