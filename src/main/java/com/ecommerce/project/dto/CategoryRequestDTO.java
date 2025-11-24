package com.ecommerce.project.dto;


import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CategoryRequestDTO {

    @Schema(description = "Category Id you wish to create", example = "101")
    private Long categoryId;

    //@NotBlank(message = "Category name should not be blank")   // if we want to give custom error message
    @Schema(description = "Category name you wish to create", example = "Iphone")
    @NotBlank
    @Size(min = 5, message = "Category must contain atleast 5 laters")
    private String categoryName;
}
