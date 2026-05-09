package com.firstclub.membership.dto;

import com.firstclub.membership.enums.UserCohort;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateUserRequest {

    @NotBlank(message = "User name is required")
    private String name;

    @Email(message = "Valid email is required")
    @NotBlank(message = "User email is required")
    private String email;

    private UserCohort cohort;
}
