package com.firstclub.membership.dto;

import com.firstclub.membership.enums.TierName;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ChangeTierRequest {

    @NotNull(message = "Tier name is required")
    private TierName tierName;
}
