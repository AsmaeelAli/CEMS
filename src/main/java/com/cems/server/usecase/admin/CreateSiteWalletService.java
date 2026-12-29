package com.cems.server.usecase.admin;

import com.cems.server.common.Roles;
import com.cems.server.common.SiteWallet;
import com.cems.server.common.UserStatus;
import com.cems.server.model.entity.AccountEntity;
import com.cems.server.model.entity.UserEntity;
import com.cems.server.repository.AccountRepository;
import com.cems.server.repository.UserRepo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
public class CreateSiteWalletService {

    // Not a BCrypt hash, so no password can ever match it
    private static final String NO_PASSWORD = "NO-LOGIN";

    private final UserRepo userRepo;
    private final AccountRepository accountRepository;

    public CreateSiteWalletService(UserRepo userRepo, AccountRepository accountRepository) {
        this.userRepo = userRepo;
        this.accountRepository = accountRepository;
    }

    // One transaction: the owner and the wallet are saved together, or not at all.
    // Returns false when the wallet already exists.
    @Transactional
    public boolean execute() {
        if (userRepo.existsByEmail(SiteWallet.OWNER_EMAIL)) {
            return false;
        }

        LocalDateTime now = LocalDateTime.now();
        UserEntity owner = userRepo.save(new UserEntity("CEMS Site Wallet", NO_PASSWORD,
                SiteWallet.OWNER_EMAIL, SiteWallet.OWNER_PHONE, Roles.USER, now, UserStatus.DISABLED));

        // Not CreateAccountService, because that one gives a starting balance of 500.
        // No alias either, so no transfer can be sent to this wallet.
        accountRepository.save(new AccountEntity(owner.getId(), BigDecimal.ZERO, null, now, now));
        return true;
    }
}
