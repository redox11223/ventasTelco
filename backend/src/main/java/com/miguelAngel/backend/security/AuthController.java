package com.miguelAngel.backend.security;

import com.miguelAngel.backend.common.ErrorResponse;
import com.miguelAngel.backend.security.dto.LoginRequest;
import com.miguelAngel.backend.security.dto.LoginResponse;
import com.miguelAngel.backend.security.jwt.JwtService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@Tag(name = "Autenticación", description = "Inicio de sesión y emisión de tokens JWT")
public class AuthController {
  private final JwtService jwtService;
  private final AuthenticationManager authenticationManager;

  @PostMapping("/login")
  @SecurityRequirements
  @Operation(summary = "Iniciar sesión", description = "Valida las credenciales y devuelve un JWT junto con los datos básicos del usuario.")
  @ApiResponses({
          @ApiResponse(responseCode = "200", description = "Autenticación correcta"),
          @ApiResponse(responseCode = "400", description = "Solicitud inválida",
                  content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
          @ApiResponse(responseCode = "401", description = "Credenciales incorrectas",
                  content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
  })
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
