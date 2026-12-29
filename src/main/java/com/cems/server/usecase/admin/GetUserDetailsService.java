package com.cems.server.usecase.admin;

import com.cems.server.model.dto.AccountResponseDto;
import com.cems.server.model.dto.UserDetailsResponseDto;
import com.cems.server.model.entity.UserEntity;
import com.cems.server.repository.AccountRepository;
import com.cems.server.repository.UserRepo;
import com.cems.server.usecase.account.AccountMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.NoSuchElementException;
import java.util.UUID;

@Service
public class GetUserDetailsService {

    private final UserRepo userRepo;
    private final AccountRepository accountRepository;
    private final AccountMapper accountMapper;

    public GetUserDetailsService(UserRepo userRepo,
                                 AccountRepository accountRepository,
                                 AccountMapper accountMapper) {
        this.userRepo = userRepo;
        this.accountRepository = accountRepository;
        this.accountMapper = accountMapper;
    }

    @Transactional(readOnly = true)
    public UserDetailsResponseDto execute(UUID id) {
        UserEntity user = userRepo.findById(id)
                .orElseThrow(() -> new NoSuchElementException("User not found"));

        AccountResponseDto account = accountRepository.findByUserId(id)
                .map(accountMapper::toDto)
                .orElse(null);

        return new UserDetailsResponseDto(user.getId(), user.getName(), user.getEmail(), user.getPhone(),
                user.getRole(), user.getStatus(), user.getCreatedAt(), account);
    }
}

