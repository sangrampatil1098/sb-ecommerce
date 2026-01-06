package com.ecommerce.project.service;

import com.ecommerce.project.dto.CartDTO;
import com.ecommerce.project.dto.CartItemDTO;
import jakarta.transaction.Transactional;

import java.util.List;

public interface CartService {
    CartDTO addProductToCart(Long productId, Integer quantity);

    List<CartDTO> getAllCarts();

    CartDTO getCart(String emailId, Long cartId);

    @Transactional
    CartDTO updateProductQuantityInCart(Long productid, int quantity);

    @Transactional
    String deleteProductFromCart(Long cartId, Long productId);

    void updateProduct(Long cardId, Long productId);

    String createOrUpdateCart(List<CartItemDTO> cartItems);
}
