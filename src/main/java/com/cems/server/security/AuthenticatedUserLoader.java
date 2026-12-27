package com.cems.server.security;

import com.cems.server.common.UserStatus;
import com.cems.server.exception.AccountBlockedException;
import com.cems.server.model.entity.UserEntity;
import com.cems.server.repository.UserRepo;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class AuthenticatedUserLoader {

    private final UserRepo userRepo;

    public AuthenticatedUserLoader(UserRepo userRepo) {
        this.userRepo = userRepo;
    }

    public AuthenticatedUser load(UUID id) {
        UserEntity user = userRepo.findById(id)
                .orElseThrow(() -> new UsernameNotFoundException("User no longer exists"));

        if (user.getStatus() == UserStatus.PENDING_VERIFICATION) {
            throw new AccountBlockedException(
                    "ACCOUNT_PENDING_VERIFICATION", "Your account is waiting for admin approval");
        }
        if (user.getStatus() == UserStatus.DISABLED) {
            throw new AccountBlockedException(
                    "ACCOUNT_DISABLED", "Your account is disabled");
        }

        // Email and role come from the database, so changes apply immediately
        return new AuthenticatedUser(user.getId(), user.getEmail(), user.getRole().name());
    }
}
