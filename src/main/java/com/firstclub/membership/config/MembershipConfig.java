package com.firstclub.membership.config;

import com.firstclub.membership.enums.BenefitType;
import com.firstclub.membership.enums.PlanType;
import com.firstclub.membership.enums.TierName;
import com.firstclub.membership.enums.UserCohort;
import com.firstclub.membership.model.Benefit;
import com.firstclub.membership.model.MembershipPlan;
import com.firstclub.membership.model.MembershipTier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Configuration
public class MembershipConfig {

    private static final double MONTHLY_PRICE = 199;
    private static final double QUARTERLY_PRICE = 499;
    private static final double YEARLY_PRICE = 1499;

    private static final int MONTHLY_DURATION_DAYS = 30;
    private static final int QUARTERLY_DURATION_DAYS = 90;
    private static final int YEARLY_DURATION_DAYS = 365;

    private static final int SILVER_MIN_ORDER_COUNT = 0;
    private static final int GOLD_MIN_ORDER_COUNT = 5;
    private static final int PLATINUM_MIN_ORDER_COUNT = 10;

    private static final double SILVER_MIN_ORDER_VALUE = 0;
    private static final double GOLD_MIN_ORDER_VALUE = 5000;
    private static final double PLATINUM_MIN_ORDER_VALUE = 15000;

    private static final double SILVER_DISCOUNT = 5;
    private static final double GOLD_DISCOUNT = 10;
    private static final double PLATINUM_DISCOUNT = 15;

    @Bean
    public Map<PlanType, MembershipPlan> membershipPlans() {
        Map<PlanType, MembershipPlan> plans = new EnumMap<>(PlanType.class);
        plans.put(PlanType.MONTHLY, createPlan(PlanType.MONTHLY, MONTHLY_PRICE, MONTHLY_DURATION_DAYS));
        plans.put(PlanType.QUARTERLY, createPlan(PlanType.QUARTERLY, QUARTERLY_PRICE, QUARTERLY_DURATION_DAYS));
        plans.put(PlanType.YEARLY, createPlan(PlanType.YEARLY, YEARLY_PRICE, YEARLY_DURATION_DAYS));
        return plans;
    }

    @Bean
    public Map<TierName, MembershipTier> membershipTiers() {
        Map<TierName, MembershipTier> tiers = new EnumMap<>(TierName.class);
        tiers.put(TierName.SILVER, createSilverTier());
        tiers.put(TierName.GOLD, createGoldTier());
        tiers.put(TierName.PLATINUM, createPlatinumTier());
        return tiers;
    }

    private MembershipPlan createPlan(PlanType planType, double price, int durationInDays) {
        return MembershipPlan.builder()
                .planType(planType)
                .price(price)
                .durationInDays(durationInDays)
                .build();
    }

    private MembershipTier createSilverTier() {
        return MembershipTier.builder()
                .tierName(TierName.SILVER)
                .benefits(List.of(freeDeliveryBenefit(), discountBenefit(SILVER_DISCOUNT)))
                .minMonthlyOrderCount(SILVER_MIN_ORDER_COUNT)
                .minMonthlyOrderValue(SILVER_MIN_ORDER_VALUE)
                .eligibleCohorts(allCohorts())
                .build();
    }

    private MembershipTier createGoldTier() {
        return MembershipTier.builder()
                .tierName(TierName.GOLD)
                .benefits(List.of(freeDeliveryBenefit(), discountBenefit(GOLD_DISCOUNT), exclusiveDealsBenefit()))
                .minMonthlyOrderCount(GOLD_MIN_ORDER_COUNT)
                .minMonthlyOrderValue(GOLD_MIN_ORDER_VALUE)
                .eligibleCohorts(Set.of(UserCohort.PREMIUM, UserCohort.VIP))
                .build();
    }

    private MembershipTier createPlatinumTier() {
        return MembershipTier.builder()
                .tierName(TierName.PLATINUM)
                .benefits(List.of(
                        freeDeliveryBenefit(),
                        discountBenefit(PLATINUM_DISCOUNT),
                        earlyAccessBenefit(),
                        prioritySupportBenefit()
                ))
                .minMonthlyOrderCount(PLATINUM_MIN_ORDER_COUNT)
                .minMonthlyOrderValue(PLATINUM_MIN_ORDER_VALUE)
                .eligibleCohorts(Set.of(UserCohort.VIP))
                .build();
    }

    private Benefit freeDeliveryBenefit() {
        return Benefit.builder()
                .benefitType(BenefitType.FREE_DELIVERY)
                .description("Free delivery on eligible orders")
                .value(0)
                .build();
    }

    private Benefit discountBenefit(double discountPercentage) {
        return Benefit.builder()
                .benefitType(BenefitType.EXTRA_DISCOUNT)
                .description("Extra " + discountPercentage + "% discount")
                .value(discountPercentage)
                .build();
    }

    private Benefit exclusiveDealsBenefit() {
        return Benefit.builder()
                .benefitType(BenefitType.EXCLUSIVE_DEALS)
                .description("Access to exclusive deals")
                .value(0)
                .build();
    }

    private Benefit earlyAccessBenefit() {
        return Benefit.builder()
                .benefitType(BenefitType.EXCLUSIVE_DEALS)
                .description("Early access to sales")
                .value(0)
                .build();
    }

    private Benefit prioritySupportBenefit() {
        return Benefit.builder()
                .benefitType(BenefitType.PRIORITY_SUPPORT)
                .description("Priority customer support")
                .value(0)
                .build();
    }

    private Set<UserCohort> allCohorts() {
        return Set.of(UserCohort.NORMAL, UserCohort.PREMIUM, UserCohort.VIP);
    }
}
