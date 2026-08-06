package com.biotrace.api.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * Generación y validación de tokens JWT.
 *
 * Un JWT tiene 3 partes separadas por puntos: cabecera, datos (claims)
 * y firma. Los datos van en Base64, NO cifrados: cualquiera puede leerlos.
 * Lo que garantiza la firma es que nadie los ha manipulado.
 * Por eso en un token nunca se mete información sensible.
 */
@Service
public class JwtService {

    private final SecretKey signingKey;
    private final long expirationMillis;

    // @Value inyecta valores del application.properties
    public JwtService(@Value("${biotrace.jwt.secret}") String secret,
                      @Value("${biotrace.jwt.expiration}") long expirationMillis) {
        // Convierte el texto del secreto en una clave HMAC-SHA válida
        this.signingKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expirationMillis = expirationMillis;
    }

    /**
     * Crea un token firmado para el usuario dado.
     */
    public String generateToken(UserDetails user) {
        Date now = new Date();

        return Jwts.builder()
                .subject(user.getUsername())        // "sub": a quién identifica
                .claim("roles", user.getAuthorities().stream()
                        .map(a -> a.getAuthority()).toList())
                .issuedAt(now)                      // "iat": cuándo se emitió
                .expiration(new Date(now.getTime() + expirationMillis))  // "exp"
                .signWith(signingKey)               // La firma: sin la clave no se falsifica
                .compact();                         // Lo serializa a String
    }

    /**
     * Extrae el nombre de usuario del token, verificando la firma por el camino.
     */
    public String extractUsername(String token) {
        return parseClaims(token).getSubject();
    }

    /**
     * Comprueba que el token es de este usuario y no ha caducado.
     */
    public boolean isTokenValid(String token, UserDetails user) {
        try {
            Claims claims = parseClaims(token);
            return claims.getSubject().equals(user.getUsername())
                    && claims.getExpiration().after(new Date());
        } catch (Exception e) {
            // Firma inválida, token corrupto o caducado: no es válido y punto
            return false;
        }
    }

    /**
     * Lee el contenido del token. verifyWith comprueba la firma:
     * si alguien manipuló los datos, lanza excepción aquí.
     */
    private Claims parseClaims(String token) {
        return Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}