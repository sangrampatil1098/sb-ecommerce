package com.ecommerce.project.service;

import com.ecommerce.project.dto.OrderDTO;
import jakarta.transaction.Transactional;


public interface OrderService {
    @Transactional
    OrderDTO placeOrder(String loggedInEmail, Long addressId, String paymentMethod, String pgName, String pgPaymentId, String pgStatus, String pgResponseMessage);
}
