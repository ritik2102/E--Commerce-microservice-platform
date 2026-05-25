package com.service;

import com.model.PaymentRequest;
import com.model.PaymentResponse;

public interface PaymentService {

    Object doPayment(PaymentRequest paymentRequest);

    PaymentResponse getPaymentDetailsByOrderId(String orderId);

}
