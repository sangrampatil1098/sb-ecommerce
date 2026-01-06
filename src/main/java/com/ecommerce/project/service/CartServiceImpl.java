package com.ecommerce.project.service;

import com.ecommerce.project.dto.CartDTO;
import com.ecommerce.project.dto.CartItemDTO;
import com.ecommerce.project.dto.ProductDTO;
import com.ecommerce.project.exception.CustomExceptions.APIException;
import com.ecommerce.project.exception.CustomExceptions.ResourceNotFoundException;
import com.ecommerce.project.model.Cart;
import com.ecommerce.project.model.CartItem;
import com.ecommerce.project.model.Product;
import com.ecommerce.project.repository.CartItemRepository;
import com.ecommerce.project.repository.CartRepository;
import com.ecommerce.project.repository.ProductRepository;
import com.ecommerce.project.security.AuthUtil;
import jakarta.transaction.Transactional;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
public class CartServiceImpl implements CartService {


    @Autowired
    CartRepository cartRepository;

    @Autowired
    AuthUtil authUtil;

    @Autowired
    ProductRepository productRepository;

    @Autowired
    CartItemRepository cartItemRepository;

    @Autowired
    ModelMapper modelMapper;

    @Value("${image.base.url}")
    String imageBaseUrl;

    @Override
    public CartDTO addProductToCart(Long productId, Integer quantity) {

        //check if cart exists if not then create one

        Cart cart = createCart();

        //fetch product

        Product product = productRepository.findById(productId).orElseThrow(() -> new ResourceNotFoundException("Product", "productId", productId));

        //perform validations

        CartItem cartItem = cartItemRepository.findCartItemByCartIdAndProductId(cart.getCardId(), productId);

        if (cartItem != null) {
            throw new APIException("Product" + product.getProductName() + "already exists in the cart");
        }
        if (product.getQuantity() < 0) {
            throw new APIException("Product " + product.getProductName() + " is not available");
        }

        if (product.getQuantity() < quantity) {
            throw new APIException("Please make an order of the " + product.getProductName() + " less than or equal to quantity " + product.getQuantity());
        }
        //create cart item

        CartItem newCartitem = new CartItem();
        newCartitem.setProduct(product);
        newCartitem.setQuantity(quantity);
        newCartitem.setPrice(product.getSpecialPrice());
        newCartitem.setDiscount(product.getDiscount());
        newCartitem.setCart(cart);

        cartItemRepository.save(newCartitem);
        product.setQuantity(product.getQuantity());
        cart.setTotalPrice(cart.getTotalPrice() + (product.getSpecialPrice() * quantity));

        cartRepository.save(cart);

        CartDTO cartDTO = modelMapper.map(cart, CartDTO.class);

        List<CartItem> cartItems = cart.getCartItems();

        Stream<ProductDTO> productDTOStream = cartItems.stream().map(item -> {
            ProductDTO productDTO = modelMapper.map(item.getProduct(), ProductDTO.class);
            productDTO.setQuantity(item.getQuantity());
            return productDTO;
        });

        cartDTO.setProductDTOS(productDTOStream.toList());

        return cartDTO;
    }

    @Override
    public List<CartDTO> getAllCarts() {
        List<Cart> carts = cartRepository.findAll();
        if (carts.isEmpty()) {
            throw new APIException("Cart doesn't exists");
        }

        List<CartDTO> cartDTOS = carts.stream().map(cart -> {

            CartDTO cartDTO = modelMapper.map(cart, CartDTO.class);
            List<ProductDTO> productDTOS = cart.getCartItems().stream().map(cartItem -> {
              ProductDTO  productDTO = modelMapper.map(cartItem.getProduct(), ProductDTO.class);
              productDTO.setQuantity(cartItem.getQuantity());
              return productDTO;
            }).toList();

            cartDTO.setProductDTOS(productDTOS);
            return cartDTO;
        }).toList();

        return cartDTOS;
    }

    @Override
    public CartDTO getCart(String emailId, Long cartId) {
        Cart cart = cartRepository.findCartByUserEmailAndCardId(emailId, cartId);

        if (cart == null) {
            throw new ResourceNotFoundException("Cart", "cartId", cartId);
        }

        CartDTO cartDTO = modelMapper.map(cart, CartDTO.class);

        List<ProductDTO> productDTOS = cart.getCartItems().stream().map(cartItem -> {
            ProductDTO productDTO = modelMapper.map(cartItem.getProduct(), ProductDTO.class);
            productDTO.setQuantity(cartItem.getQuantity());
            productDTO.setImage(constructImageUrl(productDTO.getImage()));

            return productDTO;
        }).collect(Collectors.toList());

        cartDTO.setProductDTOS(productDTOS);

        return cartDTO;
    }

    public String constructImageUrl(String imageName){
        return  imageBaseUrl.endsWith("/") ? imageBaseUrl + imageName : imageBaseUrl + "/" + imageName;
    }

    @Transactional
    @Override
    public CartDTO updateProductQuantityInCart(Long productid, int quantity) {
        String emailId = authUtil.loggedInEmail();

        Cart userCart = cartRepository.findCartByEmail(emailId);

        Long cartId = userCart.getCardId();

        Cart cart = cartRepository.findById(cartId).orElseThrow(() -> new ResourceNotFoundException("Cart", "cartId", cartId));

        Product product = productRepository.findById(productid).orElseThrow(() -> new ResourceNotFoundException("Product", "productId", productid));

        if (product.getQuantity() < 0) {
            throw new APIException("Product " + product.getProductName() + " is not available");
        }

        if (product.getQuantity() < quantity) {
            throw new APIException("Please make an order of the " + product.getProductName() + " less than or equal to quantity " + product.getQuantity());
        }

        CartItem cartItem = cartItemRepository.findCartItemByCartIdAndProductId(cartId, productid);

        if (cartItem == null) {
            throw new APIException("Product is not available in the cart");
        }

        if (cartItem.getQuantity() < 0) {
            throw new APIException("Quantity should not be less than 0");
        }
        if (cartItem.getQuantity() == 0) {
            deleteProductFromCart(cartId, productid);
        } else {
            cartItem.setQuantity(cartItem.getQuantity() + quantity);
            cartItem.setPrice(product.getSpecialPrice());
            cartItem.setDiscount(product.getDiscount());
            cart.setTotalPrice(cart.getTotalPrice() + (cartItem.getPrice() * quantity));
            cartRepository.save(cart);
        }
        CartItem updatedItem = cartItemRepository.save(cartItem);

        if (updatedItem.getQuantity() == 0) {
            cartItemRepository.deleteById(updatedItem.getCartItemId());
        }

        CartDTO cartDTO = modelMapper.map(cart, CartDTO.class);

        List<ProductDTO> productDTOS = cart.getCartItems().stream().map(item -> {
            ProductDTO productDTO = modelMapper.map(item.getProduct(), ProductDTO.class);
            productDTO.setQuantity(item.getQuantity());
            return productDTO;
        }).toList();

        cartDTO.setProductDTOS(productDTOS);

        return cartDTO;
    }

    @Transactional
    @Override
    public String deleteProductFromCart(Long cartId, Long productId) {
        Cart cart = cartRepository.findById(cartId).orElseThrow(() -> new ResourceNotFoundException("Cart", "cartId", cartId));
        CartItem cartItem = cartItemRepository.findCartItemByCartIdAndProductId(cartId, productId);

        if (cartItem == null) {
            throw new APIException("Product is not available in the cart");
        }

        cart.setTotalPrice(cart.getTotalPrice() - (cartItem.getPrice() * cartItem.getQuantity()));

        cartItemRepository.deleteByCartCardIdAndProductProductId(cartId, productId);

        return "Product " + cartItem.getProduct().getProductName() + " removed";
    }

    @Override
    public void updateProduct(Long cardId, Long productId) {

        Cart cart = cartRepository.findById(cardId).orElseThrow(() -> new ResourceNotFoundException("Cart", "cartId", cardId));

        Product product = productRepository.findById(productId).orElseThrow(() -> new ResourceNotFoundException("Product", "productId", productId));

        CartItem cartItem = cartItemRepository.findCartItemByCartIdAndProductId(cardId, productId);

        if (cartItem == null) {
            throw new APIException("Product is not available in the cart");
        }

        double cartPrice = cart.getTotalPrice() - (cartItem.getPrice() * cartItem.getQuantity());

        cartItem.setPrice(product.getSpecialPrice());

        cart.setTotalPrice(cartPrice + (cartItem.getPrice() * cartItem.getQuantity()));

        cartItem = cartItemRepository.save(cartItem);

    }

    @Transactional
    @Override
    public String createOrUpdateCart(List<CartItemDTO> cartItems) {
        String emailId = authUtil.loggedInEmail();

        Cart existingCart = cartRepository.findCartByEmail(emailId);

        if(existingCart == null){
            existingCart = new Cart();
            existingCart.setTotalPrice(0.00);
            existingCart.setUser(authUtil.loggedInUser());
            existingCart = cartRepository.save(existingCart);
        }else{
            cartItemRepository.deleteAllByCartId(existingCart.getCardId());
        }

        double totalPrice = 0.00;

        for(CartItemDTO cartItemDTO : cartItems){
            Long productId = cartItemDTO.getProductId();
            Integer quantity = cartItemDTO.getQuantity();
            Product product = productRepository.findById(productId).orElseThrow(() -> new ResourceNotFoundException("Product", "productId", productId));
//            product.setQuantity(product.getQuantity() - quantity);
            totalPrice += product.getSpecialPrice() * quantity;
            CartItem cartItem = new CartItem();
            cartItem.setProduct(product);
            cartItem.setCart(existingCart);
            cartItem.setQuantity(quantity);
            cartItem.setPrice(product.getSpecialPrice());
            cartItem.setDiscount((product.getDiscount()));
            cartItemRepository.save(cartItem);
        }

        existingCart.setTotalPrice(totalPrice);
        cartRepository.save(existingCart);

        return "Cart created/updated with new items successfully";
    }

    private Cart createCart() {
        Cart cart = cartRepository.findCartByEmail(authUtil.loggedInEmail());
        if (cart != null) {
            return cart;
        }
        Cart newCart = new Cart();
        newCart.setTotalPrice(0.00);
        newCart.setUser(authUtil.loggedInUser());
        return cartRepository.save(newCart);
    }
}
