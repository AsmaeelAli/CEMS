package com.cems.server.usecase.admin;

import com.cems.server.model.dto.AccountResponseDto;
import com.cems.server.repository.AccountRepository;
import com.cems.server.usecase.account.AccountMapper;
import com.cems.server.usecase.account.SiteWalletFinder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.NoSuchElementException;

@Service
public class GetSiteWalletService {

    private final SiteWalletFinder siteWalletFinder;
    private final AccountRepository accountRepository;
    private final AccountMapper accountMapper;

    public GetSiteWalletService(SiteWalletFinder siteWalletFinder,
                                AccountRepository accountRepository,
                                AccountMapper accountMapper) {
        this.siteWalletFinder = siteWalletFinder;
        this.accountRepository = accountRepository;
        this.accountMapper = accountMapper;
    }

    @Transactional(readOnly = true)
    public AccountResponseDto execute() {
        return accountRepository.findById(siteWalletFinder.findAccountId())
                .map(accountMapper::toDto)
                .orElseThrow(() -> new NoSuchElementException("Account not found"));
    }
}
