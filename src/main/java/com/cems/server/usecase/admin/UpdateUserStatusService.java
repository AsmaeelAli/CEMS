package com.cems.server.usecase.admin;

import com.cems.server.common.Roles;
import com.cems.server.common.SiteWallet;
import com.cems.server.common.UserStatus;
import com.cems.server.exception.BusinessRuleException;
import com.cems.server.model.entity.UserEntity;
import com.cems.server.repository.AccountRepository;
import com.cems.server.repository.UserRepo;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

import java.util.NoSuchElementException;
import java.util.UUID;

@Service
public class UpdateUserStatusService {

    private final UserRepo userRepo;
    private final AccountRepository accountRepository;
    private final ApplicationEventPublisher applicationEventPublisher;

    public UpdateUserStatusService(ApplicationEventPublisher applicationEventPublisher,
                                   UserRepo userRepo,
                                   AccountRepository accountRepository) {
        this.userRepo = userRepo;
        this.accountRepository = accountRepository;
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
        // Must stay disabled forever, so nobody can log in as the owner of the site wallet
        if (SiteWallet.OWNER_EMAIL.equals(user.getEmail())) {
            throw new BusinessRuleException("The site wallet owner cannot be modified");
        }

        // The entity guards the transition itself (409 if already in that status)
        if (target == UserStatus.ACTIVE) {
            user.activate();
        } else {
            user.disable();
        }
        // The single rule: an activated user must own an account, whatever the previous status was
        if (target == UserStatus.ACTIVE && !accountRepository.existsByUserId(user.getId())) {
            applicationEventPublisher.publishEvent(new UserApprovedEvent(user.getId()));
        }
    }
}
