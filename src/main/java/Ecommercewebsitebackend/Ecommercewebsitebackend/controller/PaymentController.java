package Ecommercewebsitebackend.Ecommercewebsitebackend.controller;

import Ecommercewebsitebackend.Ecommercewebsitebackend.io.OrderResponse;
import Ecommercewebsitebackend.Ecommercewebsitebackend.io.PaymentRequest;
import Ecommercewebsitebackend.Ecommercewebsitebackend.io.PaymentVerificationRequest;
import Ecommercewebsitebackend.Ecommercewebsitebackend.io.RazorpayOrderResponse;
import Ecommercewebsitebackend.Ecommercewebsitebackend.service.OrderService;
import Ecommercewebsitebackend.Ecommercewebsitebackend.service.RazorpayService;
import com.razorpay.RazorpayException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final RazorpayService razorpayService;
    private final OrderService orderService;

    @PostMapping("/create-order")
    @ResponseStatus(HttpStatus.CREATED)
    public RazorpayOrderResponse createRazorpayOrder(@RequestBody PaymentRequest request) throws RazorpayException {
        return razorpayService.createOrder(request.getAmount(), request.getCurrency());
    }

    @PostMapping("/verify")
    public OrderResponse verifyPayment(@RequestBody PaymentVerificationRequest request) {
        return orderService.verifyPayment(request);
    }
}
