package com.UserServiceApplication.service;

import com.UserServiceApplication.entity.Address;
import com.UserServiceApplication.entity.PaymentMethodToken;
import com.UserServiceApplication.entity.UserProfile;
import com.UserServiceApplication.entity.WishlistItem;
import com.UserServiceApplication.repo.UserProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

// service/ProfileService.java
@Service
@RequiredArgsConstructor
public class ProfileService {

    private final UserProfileRepository profiles;

    public UserProfile get(String userId) {
        return profiles.findById(userId).orElseThrow();
    }

    public UserProfile update(String userId, UserProfile partial) {
        UserProfile existing = get(userId);
        if (partial.getName() != null) existing.setName(partial.getName());
        existing.setUpdatedAt(Instant.now());
        return profiles.save(existing);
    }

    public UserProfile addAddress(String userId, Address addr) {
        UserProfile p = get(userId);
        addr.setId(UUID.randomUUID().toString());
        if (addr.isDefaultAddress()) p.getAddresses().forEach(a -> a.setDefaultAddress(false));
        p.getAddresses().add(addr);
        p.setUpdatedAt(Instant.now());
        return profiles.save(p);
    }

    public UserProfile removeAddress(String userId, String addressId) {
        UserProfile p = get(userId);
        p.getAddresses().removeIf(a -> Objects.equals(a.getId(), addressId));
        p.setUpdatedAt(Instant.now());
        return profiles.save(p);
    }

    public UserProfile addPaymentToken(String userId, PaymentMethodToken token) {
        UserProfile p = get(userId);
        if (token.isDefaultMethod()) p.getPaymentMethods().forEach(pm -> pm.setDefaultMethod(false));
        p.getPaymentMethods().add(token);
        p.setUpdatedAt(Instant.now());
        return profiles.save(p);
    }

    public UserProfile removePaymentToken(String userId, String tokenId) {
        UserProfile p = get(userId);
        p.getPaymentMethods().removeIf(pm -> Objects.equals(pm.getTokenId(), tokenId));
        p.setUpdatedAt(Instant.now());
        return profiles.save(p);
    }

    public UserProfile addWishlistItem(String userId, String productId) {
        UserProfile p = get(userId);
        p.getWishlist().add(new WishlistItem(productId, Instant.now()));
        p.setUpdatedAt(Instant.now());
        return profiles.save(p);
    }

    public UserProfile removeWishlistItem(String userId, String productId) {
        UserProfile p = get(userId);
        p.getWishlist().removeIf(w -> Objects.equals(w.getProductId(), productId));
        p.setUpdatedAt(Instant.now());
        return profiles.save(p);
    }

    public UserProfile trackOrder(String userId, String orderUid) {
        UserProfile p = get(userId);
        p.getRecentOrderUids().add(0, orderUid);
        if (p.getRecentOrderUids().size() > 50) p.getRecentOrderUids().remove(p.getRecentOrderUids().size() - 1);
        p.setUpdatedAt(Instant.now());
        return profiles.save(p);
    }
}
