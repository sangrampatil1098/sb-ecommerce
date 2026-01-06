package com.ecommerce.project.dto;


import com.ecommerce.project.model.Address;
import lombok.Data;

import java.util.Map;

@Data
public class StripePaymentDto {
    private Long amount;
    private String currency;
    private String name;
    private String email;
    private Address address;
    private String description;
    private Map<String, String> metadata;
}
