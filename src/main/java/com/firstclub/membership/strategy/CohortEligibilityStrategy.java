package com.firstclub.membership.strategy;

import com.firstclub.membership.model.MembershipTier;
import com.firstclub.membership.model.OrderSummary;
import com.firstclub.membership.model.User;
import org.springframework.stereotype.Component;

@Component
public class CohortEligibilityStrategy implements TierEligibilityStrategy {

    @Override
    public boolean isEligible(User user, OrderSummary orderSummary, MembershipTier tier) {
        return tier.getEligibleCohorts().contains(user.getCohort());
    }

    @Override
    public String getFailureMessage(MembershipTier tier) {
        return "User cohort is not eligible for tier: " + tier.getTierName();
    }
}
