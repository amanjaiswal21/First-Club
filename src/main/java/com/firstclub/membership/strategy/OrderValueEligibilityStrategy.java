package com.firstclub.membership.strategy;

import com.firstclub.membership.model.MembershipTier;
import com.firstclub.membership.model.OrderSummary;
import com.firstclub.membership.model.User;
import org.springframework.stereotype.Component;

@Component
public class OrderValueEligibilityStrategy implements TierEligibilityStrategy {

    @Override
    public boolean isEligible(User user, OrderSummary orderSummary, MembershipTier tier) {
        return orderSummary.getMonthlyOrderValue() >= tier.getMinMonthlyOrderValue();
    }

    @Override
    public String getFailureMessage(MembershipTier tier) {
        return "User does not have enough monthly order value for tier: " + tier.getTierName();
    }
}
