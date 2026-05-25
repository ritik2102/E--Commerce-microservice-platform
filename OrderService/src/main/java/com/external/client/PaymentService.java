package com.external.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import com.external.request.PaymentRequest;
import com.exception.CustomException;


@CircuitBreaker(name = "external", fallbackMethod = "fallback")
@FeignClient(name = "PAYMENT-SERVICE", path = "/payment")
public interface PaymentService {

    @PostMapping
    public ResponseEntity<Object> doPayment(@RequestBody PaymentRequest paymentRequest);

     default void fallback(Exception e){
        throw new CustomException("Payment Service is currently unavailable. Please try again later.",
        "UNAVAILABLE",
        500);
    }

}
