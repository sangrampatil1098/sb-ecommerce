package com.ecommerce.project.dto;

import com.ecommerce.project.model.Category;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductDTO {
    private Long productId;

    @NotBlank
    @Size(min = 3, message = "Product name should contain at least 3 characters")
    private String productName;


    @NotBlank
    @Size(min = 6, message = "Product description should contain at least 3 characters")
    private String description;

    private String image;

    private Integer quantity;

    private double price;

    private double specialPrice;

    private double discount;

}
