package com.firstclub.membership.repository;

import com.firstclub.membership.model.Subscription;
import org.springframework.stereotype.Repository;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class MembershipRepository {

    private final Map<String, Subscription> subscriptionByUserId = new ConcurrentHashMap<>();

    public Subscription save(Subscription subscription) {
        subscriptionByUserId.put(subscription.getUserId(), subscription);
        return subscription;
    }

    public Optional<Subscription> findByUserId(String userId) {
        return Optional.ofNullable(subscriptionByUserId.get(userId));
    }
}
