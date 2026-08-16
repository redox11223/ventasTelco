package com.miguelAngel.backend.security;

import com.miguelAngel.backend.security.dto.LoginRequest;
import com.miguelAngel.backend.security.dto.LoginResponse;
import com.miguelAngel.backend.security.jwt.JwtService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {
  private final JwtService jwtService;
  private final AuthenticationManager authenticationManager;

  @PostMapping("/login")
  public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest loginRequest){
    Authentication authentication=authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(
            loginRequest.username(),
            loginRequest.password()
    ));
    UsuarioPrincipal usuarioPrincipal = (UsuarioPrincipal) authentication.getPrincipal();
    String token=jwtService.generateToken(usuarioPrincipal);
    return ResponseEntity.ok(new LoginResponse(token,
            usuarioPrincipal.getId(),
            usuarioPrincipal.getUsername(),
            usuarioPrincipal.getRol()
            ));
  }
}
