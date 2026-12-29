package com.cems.server.usecase.admin;

import com.cems.server.common.SiteWallet;
import com.cems.server.common.UserStatus;
import com.cems.server.model.dto.UserStatsDto;
import com.cems.server.repository.UserRepo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
public class GetUserStatsService {

    private final UserRepo userRepo;

    public GetUserStatsService(UserRepo userRepo) {
        this.userRepo = userRepo;
    }

    @Transactional(readOnly = true)
    public UserStatsDto execute() {
        return new UserStatsDto(
                userRepo.countByStatusAndEmailNot(UserStatus.ACTIVE, SiteWallet.OWNER_EMAIL),
                userRepo.countByStatusAndEmailNot(UserStatus.PENDING_VERIFICATION, SiteWallet.OWNER_EMAIL),
                userRepo.countByStatusAndEmailNot(UserStatus.DISABLED, SiteWallet.OWNER_EMAIL),
                userRepo.countByCreatedAtGreaterThanEqualAndEmailNot(
                        LocalDate.now().atStartOfDay(), SiteWallet.OWNER_EMAIL));
    }
}
