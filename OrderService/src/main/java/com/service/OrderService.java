package com.service;

import com.model.OrderRequest;
import com.model.OrderResponse;

public interface OrderService {

    public long placeOrder(OrderRequest orderRequest);

    public OrderResponse getOrderDetails(long orderId);

}
