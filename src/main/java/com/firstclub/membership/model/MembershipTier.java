package com.firstclub.membership.model;

import com.firstclub.membership.enums.TierName;
import com.firstclub.membership.enums.UserCohort;
import lombok.Builder;
import lombok.Getter;

import java.util.List;
import java.util.Set;

@Getter
@Builder
public class MembershipTier {

    private final TierName tierName;
    private final List<Benefit> benefits;
    private final int minMonthlyOrderCount;
    private final double minMonthlyOrderValue;
    private final Set<UserCohort> eligibleCohorts;
}
