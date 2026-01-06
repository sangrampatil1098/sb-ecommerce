package com.ecommerce.project.controller;


import com.ecommerce.project.dto.CartDTO;
import com.ecommerce.project.dto.CartItemDTO;
import com.ecommerce.project.model.Cart;
import com.ecommerce.project.repository.CartRepository;
import com.ecommerce.project.security.AuthUtil;
import com.ecommerce.project.service.CartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class CartController {

    @Autowired
    CartService cartService;

    @Autowired
    AuthUtil authUtil;

    @Autowired
    CartRepository cartRepository;

    @PostMapping("/carts/create")
    public ResponseEntity<String> createCart(@RequestBody List<CartItemDTO> cartItems){
        String response = cartService.createOrUpdateCart(cartItems);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PostMapping("admin/carts/products/{productId}/quantity/{quantity}")
    public ResponseEntity<CartDTO> addProductToCart(@PathVariable Long productId, @PathVariable Integer quantity){
        CartDTO cartDTO = cartService.addProductToCart(productId, quantity);
        return  new ResponseEntity<>(cartDTO, HttpStatus.CREATED);
    }

    @GetMapping("/admin/carts")
    public ResponseEntity<List<CartDTO>> getAllCarts(){
        List<CartDTO> cartDTOS = cartService.getAllCarts();
        return  new ResponseEntity<List<CartDTO>>(cartDTOS, HttpStatus.FOUND);
    }

    @GetMapping("/carts/user/cart")
    public ResponseEntity<CartDTO> getCart(){
        String emailId = authUtil.loggedInEmail();
        Cart cart = cartRepository.findCartByEmail(emailId);
        Long cartId = cart.getCardId();
        CartDTO cartDTO =  cartService.getCart(emailId, cartId);
        return  new ResponseEntity<>(cartDTO, HttpStatus.OK);
    }

    @PutMapping("/admin/carts/product/{productId}/quantity/{operation}")
    public ResponseEntity<CartDTO> updateProductInCart(@PathVariable Long productId, @PathVariable String operation){
        CartDTO cartDTO = cartService.updateProductQuantityInCart(productId, operation.equalsIgnoreCase("delete") ? -1 : 1);
        return new ResponseEntity<>(cartDTO, HttpStatus.OK);
    }

    @DeleteMapping("/admin/cart/{cartId}/product/{productId}")
    public ResponseEntity<String> deleteProductfromCart(@PathVariable Long cartId, @PathVariable Long productId){
        String response = cartService.deleteProductFromCart(cartId, productId);
        return  new ResponseEntity<>(response, HttpStatus.OK);
    }
}
