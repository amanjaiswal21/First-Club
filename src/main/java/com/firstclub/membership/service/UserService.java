package com.firstclub.membership.service;

import com.firstclub.membership.dto.CreateUserRequest;
import com.firstclub.membership.enums.UserCohort;
import com.firstclub.membership.exception.ResourceNotFoundException;
import com.firstclub.membership.model.User;
import com.firstclub.membership.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User createUser(CreateUserRequest request) {
        User user = User.builder()
                .userId(UUID.randomUUID().toString())
                .name(request.getName())
                .email(request.getEmail())
                .cohort(resolveCohort(request))
                .build();

        return userRepository.save(user);
    }

    public User getUserOrThrow(String userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
    }

    private UserCohort resolveCohort(CreateUserRequest request) {
        return request.getCohort() == null ? UserCohort.NORMAL : request.getCohort();
    }
}
