package com.miguelAngel.backend.security.dto;

import com.miguelAngel.backend.usuario.Rol;

public record LoginResponse(
        String token,
        Long usuarioId,
        String username,
        Rol rol
) {
}
