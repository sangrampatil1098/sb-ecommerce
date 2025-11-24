package com.ecommerce.project.repository;

import com.ecommerce.project.model.Cart;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CartRepository extends JpaRepository<Cart, Long> {

    @Query("SELECT c from Cart c where c.user.email = ?1")
    public Cart findCartByEmail(String email);

    Cart findCartByUserEmailAndCardId(String emailId, Long cartId);


    @Query("SELECT c from Cart c JOIN FETCH c.cartItems ci JOIN FETCH ci.product p where productId = ?1")
    List<Cart> findCartByProductId(Long productId);
}
