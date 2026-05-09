package com.firstclub.membership.service;

import com.firstclub.membership.enums.PlanType;
import com.firstclub.membership.enums.SubscriptionStatus;
import com.firstclub.membership.enums.TierName;
import com.firstclub.membership.exception.BadRequestException;
import com.firstclub.membership.exception.ResourceNotFoundException;
import com.firstclub.membership.model.MembershipPlan;
import com.firstclub.membership.model.MembershipTier;
import com.firstclub.membership.model.OrderSummary;
import com.firstclub.membership.model.Subscription;
import com.firstclub.membership.model.User;
import com.firstclub.membership.repository.MembershipRepository;
import com.firstclub.membership.strategy.TierEligibilityStrategy;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

@Service
public class MembershipService {

    private final UserService userService;
    private final OrderService orderService;
    private final MembershipRepository membershipRepository;
    private final Map<PlanType, MembershipPlan> plans;
    private final Map<TierName, MembershipTier> tiers;
    private final List<TierEligibilityStrategy> eligibilityStrategies;
    private final Map<String, ReentrantLock> userLocks = new ConcurrentHashMap<>();

    public MembershipService(
            UserService userService,
            OrderService orderService,
            MembershipRepository membershipRepository,
            Map<PlanType, MembershipPlan> plans,
            Map<TierName, MembershipTier> tiers,
            List<TierEligibilityStrategy> eligibilityStrategies
    ) {
        this.userService = userService;
        this.orderService = orderService;
        this.membershipRepository = membershipRepository;
        this.plans = plans;
        this.tiers = tiers;
        this.eligibilityStrategies = eligibilityStrategies;
    }

    public Collection<MembershipPlan> getAllPlans() {
        return plans.values();
    }

    public Collection<MembershipTier> getAllTiers() {
        return tiers.values();
    }

    public List<MembershipTier> getEligibleTiers(String userId) {
        User user = userService.getUserOrThrow(userId);
        OrderSummary orderSummary = orderService.getOrderSummary(userId);

        return tiers.values()
                .stream()
                .filter(tier -> isTierEligible(user, orderSummary, tier))
                .sorted(Comparator.comparing(MembershipTier::getTierName))
                .toList();
    }

    public Subscription subscribe(String userId, PlanType planType, TierName tierName) {
        ReentrantLock lock = getUserLock(userId);
        lock.lock();

        try {
            User user = userService.getUserOrThrow(userId);
            validateNoActiveSubscription(userId);

            MembershipPlan plan = getPlanOrThrow(planType);
            MembershipTier tier = getTierOrThrow(tierName);
            OrderSummary orderSummary = orderService.getOrderSummary(userId);

            validateTierEligibility(user, orderSummary, tier);

            return membershipRepository.save(createSubscription(userId, plan, tier));
        } finally {
            lock.unlock();
        }
    }

    public Subscription changeTier(String userId, TierName tierName) {
        ReentrantLock lock = getUserLock(userId);
        lock.lock();

        try {
            User user = userService.getUserOrThrow(userId);
            Subscription subscription = getActiveSubscriptionOrThrow(userId);
            MembershipTier newTier = getTierOrThrow(tierName);
            OrderSummary orderSummary = orderService.getOrderSummary(userId);

            validateTierEligibility(user, orderSummary, newTier);
            subscription.changeTier(newTier);

            return membershipRepository.save(subscription);
        } finally {
            lock.unlock();
        }
    }

    public Subscription cancelSubscription(String userId) {
        ReentrantLock lock = getUserLock(userId);
        lock.lock();

        try {
            Subscription subscription = getActiveSubscriptionOrThrow(userId);
            subscription.cancel();
            return membershipRepository.save(subscription);
        } finally {
            lock.unlock();
        }
    }

    public Subscription getCurrentSubscription(String userId) {
        userService.getUserOrThrow(userId);

        Subscription subscription = membershipRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription not found for user: " + userId));

        expireSubscriptionIfNeeded(subscription);
        return subscription;
    }

    private void validateNoActiveSubscription(String userId) {
        Optional<Subscription> existingSubscription = membershipRepository.findByUserId(userId);
        if (existingSubscription.isPresent() && existingSubscription.get().isActive()) {
            throw new BadRequestException("User already has an active subscription");
        }
    }

    private Subscription getActiveSubscriptionOrThrow(String userId) {
        Subscription subscription = getCurrentSubscription(userId);
        if (!subscription.isActive()) {
            throw new BadRequestException("No active subscription found for user: " + userId);
        }
        return subscription;
    }

    private MembershipPlan getPlanOrThrow(PlanType planType) {
        MembershipPlan plan = plans.get(planType);
        if (plan == null) {
            throw new BadRequestException("Invalid plan type: " + planType);
        }
        return plan;
    }

    private MembershipTier getTierOrThrow(TierName tierName) {
        MembershipTier tier = tiers.get(tierName);
        if (tier == null) {
            throw new BadRequestException("Invalid tier name: " + tierName);
        }
        return tier;
    }

    private Subscription createSubscription(String userId, MembershipPlan plan, MembershipTier tier) {
        LocalDateTime now = LocalDateTime.now();

        return Subscription.builder()
                .subscriptionId(UUID.randomUUID().toString())
                .userId(userId)
                .plan(plan)
                .tier(tier)
                .status(SubscriptionStatus.ACTIVE)
                .startDate(now)
                .expiryDate(now.plusDays(plan.getDurationInDays()))
                .build();
    }

    private void validateTierEligibility(User user, OrderSummary orderSummary, MembershipTier tier) {
        eligibilityStrategies.stream()
                .filter(strategy -> !strategy.isEligible(user, orderSummary, tier))
                .findFirst()
                .ifPresent(strategy -> {
                    throw new BadRequestException(strategy.getFailureMessage(tier));
                });
    }

    private boolean isTierEligible(User user, OrderSummary orderSummary, MembershipTier tier) {
        return eligibilityStrategies.stream()
                .allMatch(strategy -> strategy.isEligible(user, orderSummary, tier));
    }

    private void expireSubscriptionIfNeeded(Subscription subscription) {
        if (subscription.getStatus() == SubscriptionStatus.ACTIVE
                && subscription.getExpiryDate().isBefore(LocalDateTime.now())) {
            subscription.markExpired();
            membershipRepository.save(subscription);
        }
    }

    private ReentrantLock getUserLock(String userId) {
        return userLocks.computeIfAbsent(userId, id -> new ReentrantLock());
    }
}
