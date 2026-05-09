package com.firstclub.membership.strategy;

import com.firstclub.membership.model.MembershipTier;
import com.firstclub.membership.model.OrderSummary;
import com.firstclub.membership.model.User;

public interface TierEligibilityStrategy {

    boolean isEligible(User user, OrderSummary orderSummary, MembershipTier tier);

    String getFailureMessage(MembershipTier tier);
}
