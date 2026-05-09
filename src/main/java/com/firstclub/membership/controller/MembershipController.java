package com.firstclub.membership.controller;

import com.firstclub.membership.dto.ChangeTierRequest;
import com.firstclub.membership.dto.CreateUserRequest;
import com.firstclub.membership.dto.OrderRequest;
import com.firstclub.membership.dto.SubscribeRequest;
import com.firstclub.membership.model.MembershipPlan;
import com.firstclub.membership.model.MembershipTier;
import com.firstclub.membership.model.OrderSummary;
import com.firstclub.membership.model.Subscription;
import com.firstclub.membership.model.User;
import com.firstclub.membership.service.MembershipService;
import com.firstclub.membership.service.OrderService;
import com.firstclub.membership.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collection;
import java.util.List;

@RestController
@RequestMapping("/v1")
public class MembershipController {

    private final UserService userService;
    private final MembershipService membershipService;
    private final OrderService orderService;

    public MembershipController(
            UserService userService,
            MembershipService membershipService,
            OrderService orderService
    ) {
        this.userService = userService;
        this.membershipService = membershipService;
        this.orderService = orderService;
    }

    @PostMapping("/users")
    @ResponseStatus(HttpStatus.CREATED)
    public User createUser(@Valid @RequestBody CreateUserRequest request) {
        return userService.createUser(request);
    }

    @GetMapping("/membership/plans")
    public Collection<MembershipPlan> getPlans() {
        return membershipService.getAllPlans();
    }

    @GetMapping("/membership/tiers")
    public Collection<MembershipTier> getTiers() {
        return membershipService.getAllTiers();
    }

    @GetMapping("/users/{userId}/membership/eligible-tiers")
    public List<MembershipTier> getEligibleTiers(@PathVariable String userId) {
        return membershipService.getEligibleTiers(userId);
    }

    @PostMapping("/users/{userId}/membership/subscribe")
    @ResponseStatus(HttpStatus.CREATED)
    public Subscription subscribe(
            @PathVariable String userId,
            @Valid @RequestBody SubscribeRequest request
    ) {
        return membershipService.subscribe(userId, request.getPlanType(), request.getTierName());
    }

    @PatchMapping("/users/{userId}/membership/tier")
    public Subscription changeTier(
            @PathVariable String userId,
            @Valid @RequestBody ChangeTierRequest request
    ) {
        return membershipService.changeTier(userId, request.getTierName());
    }

    @DeleteMapping("/users/{userId}/membership")
    public Subscription cancelSubscription(@PathVariable String userId) {
        return membershipService.cancelSubscription(userId);
    }

    @GetMapping("/users/{userId}/membership")
    public Subscription getCurrentSubscription(@PathVariable String userId) {
        return membershipService.getCurrentSubscription(userId);
    }

    @PostMapping("/users/{userId}/orders")
    @ResponseStatus(HttpStatus.CREATED)
    public OrderSummary addOrder(
            @PathVariable String userId,
            @Valid @RequestBody OrderRequest request
    ) {
        return orderService.addOrder(userId, request.getAmount());
    }
}
