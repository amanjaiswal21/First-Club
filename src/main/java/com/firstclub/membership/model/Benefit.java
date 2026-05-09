package com.firstclub.membership.model;

import com.firstclub.membership.enums.BenefitType;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class Benefit {

    private final BenefitType benefitType;
    private final String description;
    private final double value;
}
