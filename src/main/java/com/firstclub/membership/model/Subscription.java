package com.firstclub.membership.model;

import com.firstclub.membership.enums.SubscriptionStatus;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class Subscription {

    private final String subscriptionId;
    private final String userId;
    private final MembershipPlan plan;
    private MembershipTier tier;
    private SubscriptionStatus status;
    private final LocalDateTime startDate;
    private final LocalDateTime expiryDate;

    public void changeTier(MembershipTier tier) {
        this.tier = tier;
    }

    public void cancel() {
        this.status = SubscriptionStatus.CANCELLED;
    }

    public void markExpired() {
        this.status = SubscriptionStatus.EXPIRED;
    }

    public boolean isActive() {
        return status == SubscriptionStatus.ACTIVE && expiryDate.isAfter(LocalDateTime.now());
    }
}
