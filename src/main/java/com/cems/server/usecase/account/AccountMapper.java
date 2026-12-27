package com.cems.server.usecase.account;

import com.cems.server.model.dto.AccountResponseDto;
import com.cems.server.model.entity.AccountEntity;
import org.springframework.stereotype.Component;

@Component
public class AccountMapper {
    public AccountResponseDto toDto(AccountEntity account) {
        return new AccountResponseDto(account.getId(), account.getAlias(), account.getBalance(),
                account.getCurrency(), account.getCreatedAt());
    }
}
