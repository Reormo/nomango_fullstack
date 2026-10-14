package com.nomango.nomango.security;

import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import javax.crypto.SecretKey;
import java.util.Date;

@Component
public class JwtProvider {
    private final SecretKey secretKey;
    private final long expirationTime;

    public JwtProvider(@Value("${jwt.secret}") String secret, @Value("${jwt.expiration_time}") long expirationTime) {
        this.secretKey = Keys.hmacShaKeyFor(secret.getBytes());
        this.expirationTime = expirationTime;
    }

    // 1. 토큰 발급 (기존과 동일)
    public String createToken(String email) {
        Date now = new Date();
        return Jwts.builder()
                .subject(email)
                .issuedAt(now)
                .expiration(new Date(now.getTime() + expirationTime))
                .signWith(secretKey)
                .compact();
    }

    // 2. 토큰에서 이메일 꺼내기 (새로 추가)
    public String getEmailFromToken(String token) {
        return Jwts.parser()
                .verifyWith(secretKey) // 서버의 비밀키로 위조 여부 확인
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .getSubject(); // 아까 subject에 넣은 email을 꺼냄
    }

    // 3. 토큰이 유효한지(조작되지 않았는지, 만료 안 됐는지) 검증 (새로 추가)
    public boolean validateToken(String token) {
        try {
            Jwts.parser().verifyWith(secretKey).build().parseSignedClaims(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            // 토큰이 이상하거나 만료되었으면 false 반환
            return false;
        }
    }
}