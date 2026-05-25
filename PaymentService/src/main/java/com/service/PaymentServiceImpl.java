package com.service;

import java.time.Instant;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.entity.TransactionDetails;
import com.model.PaymentMode;
import com.model.PaymentRequest;
import com.model.PaymentResponse;
import com.repository.TransactionDetailsRepository;

import lombok.extern.log4j.Log4j2;


@Service
@Log4j2
public class PaymentServiceImpl implements PaymentService {

    @Autowired
    private TransactionDetailsRepository transactionDetailsRepository;

    @Override
    public Object doPayment(PaymentRequest paymentRequest) {
        log.info("Recording Payment Details: {}", paymentRequest);

        TransactionDetails transactionDetails = TransactionDetails.builder()
                                                .paymentDate(Instant.now())
                                                .paymentMode(paymentRequest.getPaymentMode().name())
                                                .paymentStatus("SUCCESS")
                                                .orderId(paymentRequest.getOrderId())
                                                .referenceNumber(paymentRequest.getReferenceNumber())
                                                .amount(paymentRequest.getAmount())
                                                .build();
        transactionDetailsRepository.save(transactionDetails);
        log.info("Transaction completed with id: {}", transactionDetails.getId());
        return transactionDetails.getId();
    }

    @Override
    public PaymentResponse getPaymentDetailsByOrderId(String orderId) {
        
        log.info("Getting payment details for order id: {}", orderId);
        TransactionDetails transactionDetails = transactionDetailsRepository.findByOrderId(Long.parseLong(orderId));
        if (transactionDetails == null) {
            log.error("No payment details found for order id: {}", orderId);
            return null;
        }
        log.info("Payment details found for order id: {}", orderId);
        PaymentResponse paymentResponse = PaymentResponse.builder()
                .paymentId(transactionDetails.getId())
                .status(transactionDetails.getPaymentStatus())
                .paymentMode(PaymentMode.valueOf(transactionDetails.getPaymentMode()))
                .amount(transactionDetails.getAmount())
                .paymentDate(transactionDetails.getPaymentDate())
                .orderId(transactionDetails.getOrderId())
                .build();
        return paymentResponse;
    }

}
