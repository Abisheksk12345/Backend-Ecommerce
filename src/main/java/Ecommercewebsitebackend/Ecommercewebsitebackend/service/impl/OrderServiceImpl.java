package Ecommercewebsitebackend.Ecommercewebsitebackend.service.impl;

// Import necessary classes
import Ecommercewebsitebackend.Ecommercewebsitebackend.entity.OrderEntity;
import Ecommercewebsitebackend.Ecommercewebsitebackend.entity.OrderItemEntity;
import Ecommercewebsitebackend.Ecommercewebsitebackend.io.*;
import Ecommercewebsitebackend.Ecommercewebsitebackend.repository.OrderEntityRepository;
import Ecommercewebsitebackend.Ecommercewebsitebackend.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service // Marks this class as a Spring service
@RequiredArgsConstructor // Lombok will generate constructor for all final fields
public class OrderServiceImpl implements OrderService {

    // Dependency injection of the order repository
    private final OrderEntityRepository orderEntityRepository;

    // ============ Create a new order ============
    @Override
    public OrderResponse createOrder(OrderRequest request) {
        // Convert incoming request to order entity
        OrderEntity newOrder = convertToOrderEntity(request);

        // Set initial payment status
        PaymentDetails paymentDetails = new PaymentDetails();
        paymentDetails.setStatus(newOrder.getPaymentMethod() == PaymentMethod.CASH ?
                PaymentDetails.PaymentStatus.COMPLETED : PaymentDetails.PaymentStatus.PENDING);
        newOrder.setPaymentDetails(paymentDetails);

        // Convert cart items to order item entities
        List<OrderItemEntity> orderItems = request.getCartItems().stream()
                .map(this::convertToOrderItemEntity)
                .collect(Collectors.toList());
        newOrder.setItems(orderItems);

        // Save to DB
        newOrder = orderEntityRepository.save(newOrder);

        // Convert to response DTO
        return convertToResponse(newOrder);
    }

    // Converts one cart item request into an order item entity
    private OrderItemEntity convertToOrderItemEntity(OrderRequest.OrderItemRequest orderItemRequest) {
        return OrderItemEntity.builder()
                .itemId(orderItemRequest.getItemId())
                .name(orderItemRequest.getName())
                .price(orderItemRequest.getPrice())
                .quantity(orderItemRequest.getQuantity())
                .build();
    }

    // Converts OrderEntity into OrderResponse
    private OrderResponse convertToResponse(OrderEntity newOrder) {
        return OrderResponse.builder()
                .orderId(newOrder.getOrderId())
                .customerName(newOrder.getCustomerName())
                .phoneNumber(newOrder.getPhoneNumber())
                .subtotal(newOrder.getSubtotal())
                .tax(newOrder.getTax())
                .grandTotal(newOrder.getGrandTotal())
                .paymentMethod(newOrder.getPaymentMethod())
                .items(newOrder.getItems().stream()
                        .map(this::convertToItemResponse)
                        .collect(Collectors.toList()))
                .paymentDetails(newOrder.getPaymentDetails())
                .createdAt(newOrder.getCreatedAt())
                .build();
    }

    // Converts OrderItemEntity to OrderItemResponse
    private OrderResponse.OrderItemResponse convertToItemResponse(OrderItemEntity orderItemEntity) {
        return OrderResponse.OrderItemResponse.builder()
                .itemId(orderItemEntity.getItemId())
                .name(orderItemEntity.getName())
                .price(orderItemEntity.getPrice())
                .quantity(orderItemEntity.getQuantity())
                .build();
    }

    // Converts OrderRequest to OrderEntity
    private OrderEntity convertToOrderEntity(OrderRequest request) {
        return OrderEntity.builder()
                .customerName(request.getCustomerName())
                .phoneNumber(request.getPhoneNumber())
                .subtotal(request.getSubtotal())
                .tax(request.getTax())
                .grandTotal(request.getGrandTotal())
                .paymentMethod(PaymentMethod.valueOf(request.getPaymentMethod()))
                .build();
    }

    // ============ Delete order by orderId ============
    @Override
    public void deleteOrder(String orderId) {
        // Fetch the order or throw error
        OrderEntity existingOrder = orderEntityRepository.findByOrderId(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        // Delete from database
        orderEntityRepository.delete(existingOrder);
    }

    // ============ Get all orders sorted by date (latest first) ============
    @Override
    public List<OrderResponse> getLatestOrders() {
        return orderEntityRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    // ============ Verify payment using Razorpay response ============
    @Override
    public OrderResponse verifyPayment(PaymentVerificationRequest request) {
        // Fetch the order
        OrderEntity existingOrder = orderEntityRepository.findByOrderId(request.getOrderId())
                .orElseThrow(() -> new RuntimeException("Order not found"));

        // Verify the Razorpay signature
        if (!verifyRazorpaySignature(
                request.getRazorpayOrderId(),
                request.getRazorpayPaymentId(),
                request.getRazorpaySignature())) {
            throw new RuntimeException("Payment verification failed");
        }

        // Update payment details
        PaymentDetails paymentDetails = existingOrder.getPaymentDetails();
        paymentDetails.setRazorpayOrderId(request.getRazorpayOrderId());
        paymentDetails.setRazorpayPaymentId(request.getRazorpayPaymentId());
        paymentDetails.setRazorpaySignature(request.getRazorpaySignature());
        paymentDetails.setStatus(PaymentDetails.PaymentStatus.COMPLETED);

        // Save the updated order
        existingOrder = orderEntityRepository.save(existingOrder);

        // Return updated response
        return convertToResponse(existingOrder);
    }

    // ============ Calculate total sales on a specific date ============
    @Override
    public Double sumSalesByDate(LocalDate date) {
        return orderEntityRepository.sumSalesByDate(date);
    }

    // ============ Count number of orders placed on a specific date ============
    @Override
    public Long countByOrderDate(LocalDate date) {
        return orderEntityRepository.countByOrderDate(date);
    }

    // ============ Return top 5 most recent orders ============
    @Override
    public List<OrderResponse> findRecentOrders() {
        return orderEntityRepository.findRecentOrders(PageRequest.of(0, 5))
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    // Dummy method for Razorpay signature verification (you can implement HMAC here)
    private boolean verifyRazorpaySignature(String razorpayOrderId, String razorpayPaymentId, String razorpaySignature) {
        return true; // For now always true (in production, use actual HMAC-SHA256 verification)
    }
}
