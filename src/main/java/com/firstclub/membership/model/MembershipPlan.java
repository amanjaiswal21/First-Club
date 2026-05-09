package com.firstclub.membership.model;

import com.firstclub.membership.enums.PlanType;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class MembershipPlan {

    private final PlanType planType;
    private final double price;
    private final int durationInDays;
}
