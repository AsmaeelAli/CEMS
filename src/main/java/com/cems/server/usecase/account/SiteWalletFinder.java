package com.cems.server.usecase.account;

import com.cems.server.common.SiteWallet;
import com.cems.server.exception.InternalSystemException;
import com.cems.server.repository.AccountRepository;
import com.cems.server.repository.UserRepo;
import org.springframework.stereotype.Component;

import java.util.UUID;

// Used by the transfer, to pay the fee, and by the admin's wallet view
@Component
public class SiteWalletFinder {

    private final UserRepo userRepo;
    private final AccountRepository accountRepository;

    public SiteWalletFinder(UserRepo userRepo, AccountRepository accountRepository) {
        this.userRepo = userRepo;
        this.accountRepository = accountRepository;
    }

    // Returns the id only, so the caller decides whether to lock the account
    public UUID findAccountId() {
        return userRepo.findByEmail(SiteWallet.OWNER_EMAIL)
                .flatMap(owner -> accountRepository.findIdByUserId(owner.getId()))
                .orElseThrow(() -> new InternalSystemException("The site wallet does not exist"));
    }
}
