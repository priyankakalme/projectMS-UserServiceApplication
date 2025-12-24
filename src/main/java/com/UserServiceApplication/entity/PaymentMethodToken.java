package com.UserServiceApplication.entity;

import jakarta.persistence.Embeddable;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Embeddable
public class PaymentMethodToken {

    private String tokenId; // from payment provider vault
    private String brand;   // VISA, MASTERCARD, etc.
    private String last4;
    private String method;  // CARD, WALLET, UPI, BNPL
    private boolean defaultMethod;
}
