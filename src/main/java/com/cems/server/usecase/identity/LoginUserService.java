package com.cems.server.usecase.identity;

import com.cems.server.common.Normalizer;
import com.cems.server.model.dto.LoginRequestDto;
import com.cems.server.model.dto.LoginResponseDto;
import com.cems.server.model.entity.UserEntity;
import com.cems.server.repository.UserRepo;
import com.cems.server.security.JwtService;
import com.cems.server.security.UserStatusChecker;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class LoginUserService {
    private final UserRepo userRepo;
    private final PasswordEncoder passwordEncoder;
    private final UserStatusChecker userStatusChecker;
    private final Normalizer normalizer;
    private final JwtService jwtService;

    public LoginUserService(UserRepo userRepo, PasswordEncoder passwordEncoder,
                            Normalizer normalizer, JwtService jwtService,
                            UserStatusChecker userStatusChecker) {

        this.userStatusChecker = userStatusChecker;
        this.userRepo = userRepo;
        this.passwordEncoder = passwordEncoder;
        this.normalizer = normalizer;
        this.jwtService = jwtService;
    }

    public LoginResponseDto execute(LoginRequestDto request) {
        String normEmail = normalizer.normalize(request.email());

        UserEntity user = userRepo.findByEmail(normEmail)
                .orElseThrow(() -> new BadCredentialsException("Invalid email or password"));

        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new BadCredentialsException("Invalid email or password");
        }

        userStatusChecker.requireActive(user);

        String token = jwtService.generateToken(user);

        return new LoginResponseDto(token, "Bearer", jwtService.getExpirationMs());
    }
}
