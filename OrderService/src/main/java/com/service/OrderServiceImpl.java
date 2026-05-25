package com.service;

import java.time.Instant;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.entity.Order;
import com.exception.CustomException;
import com.external.client.PaymentService;
import com.external.client.ProductServiceClient;
import com.external.request.PaymentRequest;
import com.external.response.PaymentResponse;
import com.model.OrderRequest;
import com.model.OrderResponse;
import com.model.ProductResponse;
import com.repository.OrderRepository;

import lombok.extern.log4j.Log4j2;


@Service
@Log4j2
public class OrderServiceImpl implements OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ProductServiceClient productServiceClient;

    @Autowired
    private PaymentService paymentService;

    @Autowired
    private RestTemplate restTemplate;

    @Override
    public long placeOrder(OrderRequest orderRequest) {

        //Order Entity -> Save the data with Status order created
        // Product Service -> Reduce the quantity of the product from Product Service
        // Payment Service -> Call the payment service to make payment -> If payment is successful then update the order status to "PLACED" else "PAYMENT_FAILED"
        // CANCELLED- If any of the above steps fails then update the order status to "FAILED"
        log.info("Placing Order Request: {}", orderRequest);

        productServiceClient.reduceQuantity(orderRequest.getProductId(), orderRequest.getQuantity());

        log.info("Creating Order with Status CREATED");

        Order order = Order.builder()
                .amount(orderRequest.getTotalAmount())
                .orderStatus("CREATED")
                .productId(orderRequest.getProductId())
                .orderDate(Instant.now())
                .quantity(orderRequest.getQuantity())
                .build();

        order = orderRepository.save(order);

        log.info("Initiating Payment for Order Id: {}", order.getId());
        PaymentRequest paymentRequest = PaymentRequest.builder()
                .orderId(order.getId())
                .amount(orderRequest.getTotalAmount())
                .paymentMode(orderRequest.getPaymentMode())
                .build();
        String orderStatus = null;
        try {
            paymentService.doPayment(paymentRequest);
            log.info("Payment successful for Order Id: {}", order.getId());
            orderStatus = "PLACED";
        } catch (Exception e) {
            log.error("Payment failed for Order Id: {}, Error: {}", order.getId(), e.getMessage());
            orderStatus = "PAYMENT_FAILED";
        }
        order.setOrderStatus(orderStatus);
        orderRepository.save(order);
        log.info("Order Created with Id: {}", order.getId());
        return order.getId();
    }

    @Override
    public OrderResponse getOrderDetails(long orderId) {

        log.info("Fetching order details for Order Id: {}", orderId);

        Order order = orderRepository.findById(orderId)
                                    .orElseThrow(() -> new CustomException("Order not found for Order Id: " + orderId,"NOT_FOUND",404));

        log.info("Invoking product service to fetch the product for id: {}", order.getProductId());

        ProductResponse productResponse = restTemplate.getForObject(
            "http://PRODUCT-SERVICE/product/" + order.getProductId(), 
            ProductResponse.class
        );

        log.info("Getting payment information from payment service for order id: {}", orderId);
        PaymentResponse paymentResponse
            = restTemplate.getForObject(
                "http://PAYMENT-SERVICE/payment/order/"+ order.getId(), 
                PaymentResponse.class);

        OrderResponse.PaymentDetails paymentDetails = OrderResponse.PaymentDetails.builder()
                .paymentId(paymentResponse.getPaymentId())
                .paymentStatus(paymentResponse.getStatus())
                .paymentMode(paymentResponse.getPaymentMode())
                .paymentDate(paymentResponse.getPaymentDate())
                .build();

        OrderResponse.ProductDetails productDetails = OrderResponse.ProductDetails.builder()
                    .productId(productResponse.getProductId())
                    .productName(productResponse.getProductName())
                    .price(productResponse.getPrice())
                    .quantity(order.getQuantity())
                    .build();

        OrderResponse orderResponse = OrderResponse.builder()
                .orderId(order.getId())
                .orderDate(order.getOrderDate())
                .orderStatus(order.getOrderStatus())
                .amount(order.getAmount())
                .productDetails(productDetails)
                .paymentDetails(paymentDetails)
                .build();

        return orderResponse;
    }
}