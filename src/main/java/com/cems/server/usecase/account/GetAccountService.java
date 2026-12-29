package com.cems.server.usecase.account;

import com.cems.server.model.dto.AccountResponseDto;
import com.cems.server.repository.AccountRepository;
import com.cems.server.security.AuthenticatedUser;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.NoSuchElementException;

@Service
public class GetAccountService {

    private final AccountRepository accountRepository;
    private final AccountMapper accountMapper;

    public GetAccountService(AccountRepository accountRepository, AccountMapper accountMapper) {
        this.accountRepository = accountRepository;
        this.accountMapper = accountMapper;
    }

    @Transactional(readOnly = true)
    public AccountResponseDto execute() {
        // The owner comes from the token, so a user can only ever read their own account
        AuthenticatedUser user = (AuthenticatedUser) SecurityContextHolder
                .getContext().getAuthentication().getPrincipal();

        return accountRepository.findByUserId(user.id())
                .map(accountMapper::toDto)
                .orElseThrow(() -> new NoSuchElementException("You do not own an account"));
    }
}
