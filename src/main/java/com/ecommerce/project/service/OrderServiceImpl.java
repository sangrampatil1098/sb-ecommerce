package com.ecommerce.project.service;

import com.ecommerce.project.dto.OrderDTO;
import com.ecommerce.project.dto.OrderItemDTO;
import com.ecommerce.project.exception.CustomExceptions.APIException;
import com.ecommerce.project.exception.CustomExceptions.ResourceNotFoundException;
import com.ecommerce.project.model.*;
import com.ecommerce.project.repository.*;
import jakarta.transaction.Transactional;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;


@Service
public class OrderServiceImpl implements OrderService{

    @Autowired
    CartRepository cartRepository;

    @Autowired
    AddressRepository addressRepository;

    @Autowired
    PaymentRepository paymentRepository;

    @Autowired
    OrderRepository orderRepository;

    @Autowired
    OrderItemRepository orderItemRepository;

    @Autowired
    ProductRepository productRepository;

    @Autowired
    CartService cartService;

    @Autowired
    ModelMapper modelMapper;

    @Override
    @Transactional
    public OrderDTO placeOrder(String loggedInEmail, Long addressId, String paymentMethod, String pgName, String pgPaymentId, String pgStatus, String pgResponseMessage) {

        Cart cart = cartRepository.findCartByEmail(loggedInEmail);
        if(cart == null){
            throw new ResourceNotFoundException("Cart", "emailId", loggedInEmail);
        }

        Address address = addressRepository.findById(addressId).orElseThrow(() -> new ResourceNotFoundException("Address", "addressId", addressId));

        Order order = new Order();

        order.setOrderDate(LocalDate.now());
        order.setOrderStatus("Order Accepted!");
        order.setEmail(loggedInEmail);
        order.setTotalAmount(cart.getTotalPrice());
        order.setAddress(address);

        Payment payment = new Payment(paymentMethod,pgPaymentId, pgStatus, pgResponseMessage, pgName);

        payment.setOrder(order);

        Payment savedPayment = paymentRepository.save(payment);

        order.setPayment(savedPayment);

        Order savedOrder =  orderRepository.save(order);

        List<CartItem> cartItems = cart.getCartItems();

        if(cartItems.isEmpty()){
            throw new APIException("Cart is empty");
        }

        List<OrderItem> orderItems = new ArrayList<>();

        for(CartItem cartItem : cartItems){
            OrderItem orderItem = new OrderItem();
            orderItem.setProduct(cartItem.getProduct());
            orderItem.setOrder(savedOrder);
            orderItem.setDiscount(cartItem.getDiscount());
            orderItem.setQuantity(cartItem.getQuantity());
            orderItem.setOrderedProductPrice(cartItem.getPrice());
            orderItems.add(orderItem);
        }

        List<OrderItem> savedOrderItemList = orderItemRepository.saveAll(orderItems);

        cart.getCartItems().forEach(item -> {
            Product product = item.getProduct();
            product.setQuantity(product.getQuantity() - item.getQuantity());
            productRepository.save(product);
            cartService.deleteProductFromCart(cart.getCardId(), product.getProductId());
        });

        OrderDTO orderDTO = modelMapper.map(savedOrder,OrderDTO.class);

        orderItems.forEach(orderItem -> {
            orderDTO.getOrderItems().add(modelMapper.map(orderItem, OrderItemDTO.class));
        });

        orderDTO.setAddressId(addressId);

        return orderDTO;
    }
}
