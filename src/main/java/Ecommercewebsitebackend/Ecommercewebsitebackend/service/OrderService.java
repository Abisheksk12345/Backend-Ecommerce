package Ecommercewebsitebackend.Ecommercewebsitebackend.service;

import java.util.List;

import Ecommercewebsitebackend.Ecommercewebsitebackend.io.OrderRequest;
import Ecommercewebsitebackend.Ecommercewebsitebackend.io.OrderResponse;
import Ecommercewebsitebackend.Ecommercewebsitebackend.io.PaymentVerificationRequest;


import java.time.LocalDate;
import java.util.List;

public interface OrderService {

    OrderResponse createOrder(OrderRequest request);

    void deleteOrder(String orderId);

    List<OrderResponse> getLatestOrders();

    OrderResponse verifyPayment(PaymentVerificationRequest request);

    Double sumSalesByDate(LocalDate date);

    Long countByOrderDate(LocalDate date);

    List<OrderResponse> findRecentOrders();
}
