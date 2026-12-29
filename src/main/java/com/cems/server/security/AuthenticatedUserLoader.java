package com.cems.server.security;

import com.cems.server.model.entity.UserEntity;
import com.cems.server.repository.UserRepo;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class AuthenticatedUserLoader {

    private final UserRepo userRepo;
    private final UserStatusChecker userStatusChecker;

    public AuthenticatedUserLoader(UserRepo userRepo, UserStatusChecker userStatusChecker) {
        this.userRepo = userRepo;
        this.userStatusChecker = userStatusChecker;
    }

    public AuthenticatedUser load(UUID id) {
        UserEntity user = userRepo.findById(id)
                .orElseThrow(() -> new UsernameNotFoundException("User no longer exists"));

        userStatusChecker.requireActive(user);

        // Email and role come from the database, so changes apply immediately
        return new AuthenticatedUser(user.getId(), user.getEmail(), user.getRole().name());
    }
}
