package com.cems.server.security;

import com.cems.server.common.UserStatus;
import com.cems.server.exception.AccountBlockedException;
import com.cems.server.model.entity.UserEntity;
import org.springframework.stereotype.Component;

// Used by both the login and the JWT filter, so the two always apply the same rule
@Component
public class UserStatusChecker {

    public void requireActive(UserEntity user) {
        if (user.getStatus() == UserStatus.PENDING_VERIFICATION) {
            throw new AccountBlockedException(
                    "ACCOUNT_PENDING_VERIFICATION", "Your account is waiting for admin approval");
        }
        if (user.getStatus() == UserStatus.DISABLED) {
            throw new AccountBlockedException(
                    "ACCOUNT_DISABLED", "Your account is disabled");
        }
    }
}
