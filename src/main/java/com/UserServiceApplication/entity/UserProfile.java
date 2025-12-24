package com.UserServiceApplication.entity;

import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "profiles")
public class UserProfile {
    @Id
    private String id; // same as userId
    private String name;
    @ElementCollection
    private List<Address> addresses = new ArrayList<>();
    @ElementCollection
    private List<PaymentMethodToken> paymentMethods = new ArrayList<>();
    @ElementCollection
    private List<WishlistItem> wishlist = new ArrayList<>();
    private List<String> recentOrderUids = new ArrayList<>(); // references to Order service
    private Instant createdAt;
    private Instant updatedAt;
}
