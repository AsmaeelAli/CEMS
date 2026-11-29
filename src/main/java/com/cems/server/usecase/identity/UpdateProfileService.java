package com.cems.server.usecase.identity;

import com.cems.server.model.dto.UpdateProfileRequestDto;
import com.cems.server.model.dto.UserProfileResponseDto;
import com.cems.server.model.entity.UserEntity;
import com.cems.server.repository.UserRepo;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.NoSuchElementException;
import java.util.UUID;

@Service
public class UpdateProfileService {

    private final UserRepo userRepo;

    public UpdateProfileService(UserRepo userRepo) {
        this.userRepo = userRepo;
    }

    @Transactional
    public UserProfileResponseDto execute(UpdateProfileRequestDto request) {
        UUID userId = UUID.fromString(
                SecurityContextHolder.getContext()
                        .getAuthentication()
                        .getName()
        );

        UserEntity user = userRepo.findById(userId)
                .orElseThrow(() -> new NoSuchElementException("User not found"));

        user.setName(request.name());
        userRepo.save(user);

        return new UserProfileResponseDto(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole()
        );
    }
}
