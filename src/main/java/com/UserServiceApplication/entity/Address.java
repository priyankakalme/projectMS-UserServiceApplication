package com.UserServiceApplication.entity;

import jakarta.persistence.Embeddable;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Embeddable
public class Address {

    private String id;
    @NotBlank
    private String line1;
    private String line2;
    @NotBlank private String city;
    @NotBlank private String zip;
    @NotBlank private String country;
    private boolean defaultAddress;
}
