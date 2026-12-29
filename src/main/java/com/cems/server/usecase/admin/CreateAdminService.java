package com.cems.server.usecase.admin;

import com.cems.server.common.Normalizer;
import com.cems.server.common.UserStatus;
import com.cems.server.model.dto.RegisterRequestDto;
import com.cems.server.model.entity.UserEntity;
import com.cems.server.repository.UserRepo;
import com.cems.server.usecase.identity.RegisterUserService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CreateAdminService {

    private final UserRepo userRepo;
    private final Normalizer normalizer;
    private final RegisterUserService registerUserService;
    private final UpdateUserStatusService updateUserStatusService;

    public CreateAdminService(UserRepo userRepo, Normalizer normalizer,
                              RegisterUserService registerUserService,
                              UpdateUserStatusService updateUserStatusService) {
        this.userRepo = userRepo;
        this.normalizer = normalizer;
        this.registerUserService = registerUserService;
        this.updateUserStatusService = updateUserStatusService;
    }

    // One transaction for all the steps: either the admin is complete, or nothing is saved.
    // Returns false when the email is already registered.
    @Transactional
    public boolean execute(RegisterRequestDto request) {
        String email = normalizer.normalize(request.email());
        if (userRepo.existsByEmail(email)) {
            return false;
        }

        registerUserService.execute(request);
        UserEntity user = userRepo.findByEmail(email).orElseThrow();

        // pending -> active publishes UserApprovedEvent, which creates the account after the commit
        updateUserStatusService.execute(user.getId(), UserStatus.ACTIVE);

        // Last, because UpdateUserStatusService refuses to modify admins
        user.promoteToAdmin();
        return true;
    }
}
