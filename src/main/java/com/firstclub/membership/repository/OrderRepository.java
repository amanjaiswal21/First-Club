package com.firstclub.membership.repository;

import com.firstclub.membership.model.OrderSummary;
import org.springframework.stereotype.Repository;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class OrderRepository {

    private final Map<String, OrderSummary> orderSummaryByUserId = new ConcurrentHashMap<>();

    public OrderSummary getOrCreate(String userId) {
        return orderSummaryByUserId.computeIfAbsent(userId, OrderSummary::new);
    }
}
