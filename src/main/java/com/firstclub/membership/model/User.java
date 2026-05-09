package com.firstclub.membership.model;

import com.firstclub.membership.enums.UserCohort;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class User {

    private final String userId;
    private final String name;
    private final String email;
    private final UserCohort cohort;
}
