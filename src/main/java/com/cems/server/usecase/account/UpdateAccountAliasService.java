package com.cems.server.usecase.account;

import com.cems.server.common.Normalizer;
import com.cems.server.exception.ConflictException;
import com.cems.server.model.dto.AccountResponseDto;
import com.cems.server.model.entity.AccountEntity;
import com.cems.server.repository.AccountRepository;
import com.cems.server.security.AuthenticatedUser;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.NoSuchElementException;

@Service
public class UpdateAccountAliasService {

    private final AccountRepository accountRepository;
    private final AccountMapper accountMapper;
    private final Normalizer normalizer;

    public UpdateAccountAliasService(AccountRepository accountRepository,
                                     AccountMapper accountMapper,
                                     Normalizer normalizer) {
        this.accountRepository = accountRepository;
        this.accountMapper = accountMapper;
        this.normalizer = normalizer;
    }

    @Transactional
    public AccountResponseDto execute(String alias) {

        AuthenticatedUser user = (AuthenticatedUser) SecurityContextHolder
                .getContext().getAuthentication().getPrincipal();

        AccountEntity account = accountRepository.findIdByUserId(user.id())
                .flatMap(accountRepository::findByIdForUpdate)
                .orElseThrow(() -> new NoSuchElementException("You do not own an account"));

        String normalizedAlias = normalizer.normalize(alias);

        if (!normalizedAlias.equals(account.getAlias())) {
            if (accountRepository.existsByAlias(normalizedAlias)) {
                throw new ConflictException("Alias already exists");
            }
            account.changeAlias(normalizedAlias);
        }
        return accountMapper.toDto(account);
    }
}

