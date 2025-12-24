package com.UserServiceApplication.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.Set;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name="UserAccount")
public class UserAccount {

    @Id
    private String id;
    @Email
    private String email;
    private String phone;
    private String provider; // LOCAL, GOOGLE, APPLE, FACEBOOK
    private String passwordHash; // for LOCAL only
    private boolean mfaEnabled;
    private Set<String> roles; // USER, ADMIN
    private Instant createdAt;
    private Instant updatedAt;
}
