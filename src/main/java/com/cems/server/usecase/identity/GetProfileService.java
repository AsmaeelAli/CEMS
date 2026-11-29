package com.cems.server.usecase.identity;


import com.cems.server.model.dto.RegisterResponseDto;
import com.cems.server.model.dto.UserProfileResponseDto;
import com.cems.server.model.entity.UserEntity;
import com.cems.server.repository.UserRepo;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.NoSuchElementException;
import java.util.UUID;

@Service
public class GetProfileService {

    private final UserRepo userRepo;

    public GetProfileService(UserRepo userRepo) {
        this.userRepo = userRepo;
    }

    public RegisterResponseDto execute() {

        UUID userId = UUID.fromString(
                SecurityContextHolder.getContext()
                        .getAuthentication()
                        .getName()
        );

        UserEntity user = userRepo.findById(userId)
                .orElseThrow(() -> new NoSuchElementException("User not found"));



        return new RegisterResponseDto(
                user.getName(),
                user.getEmail(),
                user.getCreatedAt()
        );
    }
}