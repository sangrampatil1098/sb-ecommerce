package com.ecommerce.project.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.ArrayList;
import java.util.List;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Address {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long addressId;

    @NotBlank
    @Size(min = 5, message = "Street should contain at least 5 letters")
    private String street;

    @NotBlank
    @Size(min = 5, message = "Building name should contain at least 5 letters")
    private String buildingName;

    @NotBlank
    @Size(min = 5, message = "Street should contain at least 5 letters")
    private String state;

    @NotBlank
    @Size(min = 2, message = "Country should contain at least 2 letters")
    private String country;

    @NotBlank
    @Size(min = 2, message = "City should contain at least 2 letters")
    private String city;

    @NotBlank
    @Size(min = 5, message = "Pincode should contain at least 5 letters")
    private String pincode;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;
}
