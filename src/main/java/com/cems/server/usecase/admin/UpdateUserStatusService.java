package com.cems.server.usecase.admin;

import com.cems.server.common.Roles;
import com.cems.server.common.UserStatus;
import com.cems.server.exception.BusinessRuleException;
import com.cems.server.model.entity.UserEntity;
import com.cems.server.repository.UserRepo;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

import java.util.NoSuchElementException;
import java.util.UUID;

@Service
public class UpdateUserStatusService {

    private final UserRepo userRepo;
    private final ApplicationEventPublisher applicationEventPublisher;

    public UpdateUserStatusService(ApplicationEventPublisher applicationEventPublisher,
                                   UserRepo userRepo) {
        this.userRepo = userRepo;
        this.applicationEventPublisher = applicationEventPublisher;
    }

    @Transactional
    public void execute(UUID id, UserStatus target) {
        // Fail fast before touching the database
        if (target == UserStatus.PENDING_VERIFICATION) {
            throw new BusinessRuleException("Users cannot be moved back to pending verification");
        }

        UserEntity user = userRepo.findById(id)
                .orElseThrow(() -> new NoSuchElementException("User not found"));

        if (user.getRole() == Roles.ADMIN) {
            throw new BusinessRuleException("Admin accounts cannot be modified");
        }

        UserStatus previous = user.getStatus();

        // The entity guards the transition itself (409 if already in that status)
        if (target == UserStatus.ACTIVE) {
            user.activate();
        } else {
            user.disable();
        }
        // The single rule: only pending -> active triggers account creation
        if (previous == UserStatus.PENDING_VERIFICATION && target == UserStatus.ACTIVE) {
            applicationEventPublisher.publishEvent(new UserApprovedEvent(user.getId()));
        }
    }
}
