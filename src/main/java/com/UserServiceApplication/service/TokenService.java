package com.UserServiceApplication.service;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.Collection;
import java.util.Date;

@Service
public class TokenService {

    @Value("${security.jwt.issuer}") private String issuer;
    @Value("${password-reset.signing-key}") private String signingKey;
    @Value("${security.jwt.access-token-ttl-minutes}") private long accessTtl;
    @Value("${security.jwt.refresh-token-ttl-hours}") private long refreshTtl;

    public String issueAccessToken(String userId, Collection<String> roles) {
        return Jwts.builder()
                .setIssuer(issuer).setSubject(userId)
                .claim("roles", roles)
                .setExpiration(Date.from(Instant.now().plus(Duration.ofMinutes(accessTtl))))
                .signWith(Keys.hmacShaKeyFor(signingKey.getBytes()), SignatureAlgorithm.HS256)
                .compact();
    }

    public String issueRefreshToken(String userId) {
        return Jwts.builder()
                .setIssuer(issuer).setSubject(userId)
                .setExpiration(Date.from(Instant.now().plus(Duration.ofHours(refreshTtl))))
                .signWith(Keys.hmacShaKeyFor(signingKey.getBytes()), SignatureAlgorithm.HS256)
                .compact();
    }
}
