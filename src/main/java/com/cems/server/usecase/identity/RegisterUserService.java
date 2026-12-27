package com.cems.server.usecase.identity;

import com.cems.server.common.Normalizer;
import com.cems.server.common.Roles;
import com.cems.server.common.UserStatus;
import com.cems.server.exception.ConflictException;
import com.cems.server.model.dto.RegisterRequestDto;
import com.cems.server.model.dto.RegisterResponseDto;
import com.cems.server.model.entity.UserEntity;
import com.cems.server.repository.UserRepo;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class RegisterUserService {
    private final UserRepo userRepo;
    private final PasswordEncoder passwordEncoder;
    private final Normalizer normalizer;

    public RegisterUserService(UserRepo userRepo, PasswordEncoder passwordEncoder, Normalizer normalizer) {
        this.userRepo = userRepo;
        this.passwordEncoder = passwordEncoder;
        this.normalizer = normalizer;
    }

    @Transactional
    public RegisterResponseDto execute(RegisterRequestDto request) {
        String normEmail = normalizer.normalize(request.email());

        if(userRepo.existsByEmail(normEmail)) {
            throw new ConflictException("Email already registered");
        }

        if(userRepo.existsByPhone(request.phone())){
            throw new ConflictException("Phone number already registered");
        }

        UserEntity user = new UserEntity(
                request.name(),
                passwordEncoder.encode(request.password()),
                normEmail,
                request.phone(),
                Roles.USER,
                LocalDateTime.now(),
                UserStatus.PENDING_VERIFICATION
        );
        userRepo.save(user);

        return new RegisterResponseDto(
                user.getName(),
                user.getEmail(),
                user.getCreatedAt()
        );
    }
}