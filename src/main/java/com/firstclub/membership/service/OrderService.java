package com.firstclub.membership.service;

import com.firstclub.membership.model.OrderSummary;
import com.firstclub.membership.repository.OrderRepository;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final UserService userService;
    private final Map<String, ReentrantLock> userLocks = new ConcurrentHashMap<>();

    public OrderService(OrderRepository orderRepository, UserService userService) {
        this.orderRepository = orderRepository;
        this.userService = userService;
    }

    public OrderSummary addOrder(String userId, double amount) {
        userService.getUserOrThrow(userId);

        ReentrantLock lock = getUserLock(userId);
        lock.lock();

        try {
            OrderSummary summary = orderRepository.getOrCreate(userId);
            summary.addOrder(amount);
            return summary;
        } finally {
            lock.unlock();
        }
    }

    public OrderSummary getOrderSummary(String userId) {
        userService.getUserOrThrow(userId);
        return orderRepository.getOrCreate(userId);
    }

    private ReentrantLock getUserLock(String userId) {
        return userLocks.computeIfAbsent(userId, id -> new ReentrantLock());
    }
}
