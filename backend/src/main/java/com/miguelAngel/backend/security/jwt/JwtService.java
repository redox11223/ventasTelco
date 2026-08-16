package com.miguelAngel.backend.security.jwt;

import com.miguelAngel.backend.security.UsuarioPrincipal;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;

@Service
public class JwtService {

  @Value("${jwt.secret}")
  private String secretKey;

  @Value("${jwt.expiration-ms}")
  private long expirationMs;

  public String generateToken(UsuarioPrincipal principal) {
    return Jwts.builder()
            .subject(principal.getUsername())
            .claim("usuarioId", principal.getId())
            .claim("rol", principal.getRol().name())
            .claim("supervisorId", principal.getSupervisorId())
            .issuedAt(new Date())
            .expiration(new Date(System.currentTimeMillis() + expirationMs))
            .signWith(getSigningKey())
            .compact();
  }

  public String extractUsername(String token) {
    return extractClaims(token).getSubject();
  }

  public Long extractUsuarioId(String token) {
    return extractClaims(token).get("usuarioId", Long.class);
  }

  public String extractRol(String token) {
    return extractClaims(token).get("rol", String.class);
  }

  public boolean isTokenValid(String token, UserDetails userDetails) {
    try {
      String username = extractUsername(token);
      return username.equals(userDetails.getUsername()) && !isTokenExpired(token);
    } catch (JwtException e) {
      return false;
    }
  }

  private boolean isTokenExpired(String token) {
    return extractClaims(token).getExpiration().before(new Date());
  }

  private Claims extractClaims(String token) {
    return Jwts.parser()
            .verifyWith(getSigningKey())
            .build()
            .parseSignedClaims(token)
            .getPayload();
  }

  private SecretKey getSigningKey() {
    byte[] keyBytes = Decoders.BASE64.decode(secretKey);
    return Keys.hmacShaKeyFor(keyBytes);
  }
}
