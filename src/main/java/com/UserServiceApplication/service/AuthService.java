package com.UserServiceApplication.service;

import com.UserServiceApplication.entity.ResetToken;
import com.UserServiceApplication.entity.UserAccount;
import com.UserServiceApplication.entity.UserProfile;
import com.UserServiceApplication.repo.ResetTokenRepository;
import com.UserServiceApplication.repo.UserAccountRepository;
import com.UserServiceApplication.repo.UserProfileRepository;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserAccountRepository users;
    private final UserProfileRepository profiles;
    private final ResetTokenRepository resetTokens;
    private final PasswordEncoder encoder = new BCryptPasswordEncoder();
    private final JavaMailSender mailSender;
    @Value("${password-reset.ttl-minutes}") private long resetTtlMinutes;
    @Value("${password-reset.signing-key}") private String signingKey;

    public UserAccount registerLocal(String email, String phone, String rawPassword) {
        users.findByEmail(email).ifPresent(u -> { throw new IllegalArgumentException("Email already in use"); });
        UserAccount ua = UserAccount.builder()
                .email(email).phone(phone).provider("LOCAL")
                .passwordHash(encoder.encode(rawPassword))
                .mfaEnabled(false).roles(Set.of("USER"))
                .createdAt(Instant.now()).updatedAt(Instant.now())
                .build();
        ua = users.save(ua);

        UserProfile profile = UserProfile.builder()
                .id(ua.getId()).createdAt(Instant.now()).updatedAt(Instant.now())
                .build();
        profiles.save(profile);
        return ua;
    }

    // Social registration (OIDC): user comes with verified email from IdP
    public UserAccount registerSocial(String email, String provider) {
        UserAccount ua = users.findByEmail(email).orElseGet(() -> users.save(UserAccount.builder()
                .email(email).provider(provider).roles(Set.of("USER"))
                .createdAt(Instant.now()).updatedAt(Instant.now()).build()));
        profiles.findById(ua.getId()).orElseGet(() -> profiles.save(UserProfile.builder()
                .id(ua.getId()).createdAt(Instant.now()).updatedAt(Instant.now()).build()));
        return ua;
    }

    public void enableMfa(String userId, boolean enable) {
        UserAccount ua = users.findById(userId).orElseThrow();
        ua.setMfaEnabled(enable);
        ua.setUpdatedAt(Instant.now());
        users.save(ua);
    }

    public void requestPasswordReset(String email) {
        UserAccount ua = users.findByEmail(email).orElseThrow(() -> new IllegalArgumentException("Not found"));
        String token = Jwts.builder()
                .setSubject(ua.getId())
                .setIssuedAt(new Date())
                .setExpiration(Date.from(Instant.now().plus(Duration.ofMinutes(resetTtlMinutes))))
                .signWith(Keys.hmacShaKeyFor(signingKey.getBytes()), SignatureAlgorithm.HS256)
                .compact();
        resetTokens.save(ResetToken.builder()
                .userId(ua.getId()).token(token).expiresAt(Instant.now().plus(Duration.ofMinutes(resetTtlMinutes))).used(false).build());
        // send email
        SimpleMailMessage msg = new SimpleMailMessage();
        msg.setTo(email);
        msg.setSubject("Password reset");
        msg.setText("Use this token to reset your password: " + token);
        mailSender.send(msg);
    }

    public void confirmPasswordReset(String token, String newPassword) {
        ResetToken rt = resetTokens.findByToken(token).orElseThrow(() -> new IllegalArgumentException("Invalid token"));
        if (rt.isUsed() || Instant.now().isAfter(rt.getExpiresAt())) throw new IllegalArgumentException("Expired/used token");
        String userId = Jwts.parserBuilder().setSigningKey(Keys.hmacShaKeyFor(signingKey.getBytes())).build()
                .parseClaimsJws(token).getBody().getSubject();
        UserAccount ua = users.findById(userId).orElseThrow();
        ua.setPasswordHash(encoder.encode(newPassword));
        ua.setUpdatedAt(Instant.now());
        users.save(ua);
        rt.setUsed(true); resetTokens.save(rt);
    }
}
