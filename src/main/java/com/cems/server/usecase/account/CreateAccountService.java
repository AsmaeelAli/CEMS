package com.cems.server.usecase.account;

import com.cems.server.exception.ConflictException;
import com.cems.server.model.dto.AccountResponseDto;
import com.cems.server.model.entity.AccountEntity;
import com.cems.server.repository.AccountRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class CreateAccountService {

    private final AccountRepository accountRepository;
    private final AccountMapper accountMapper;

    public CreateAccountService(AccountRepository accountRepository,
                                AccountMapper accountMapper) {
        this.accountRepository = accountRepository;
        this.accountMapper = accountMapper;
    }

    @Transactional
    public AccountResponseDto execute(UUID userId) {
        if (accountRepository.existsByUserId(userId)) {
            throw new ConflictException("User already has an account");
        }
        LocalDateTime now = LocalDateTime.now();
        AccountEntity account = new AccountEntity(userId, BigDecimal.valueOf(500), null, now, now);
        return accountMapper.toDto(accountRepository.save(account));
    }
}

