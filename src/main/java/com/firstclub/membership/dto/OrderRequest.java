package com.firstclub.membership.dto;

import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OrderRequest {

    @Positive(message = "Order amount should be greater than zero")
    private double amount;
}
