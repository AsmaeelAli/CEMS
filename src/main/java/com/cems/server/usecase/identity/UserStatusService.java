package com.cems.server.usecase.identity;

import com.cems.server.model.entity.UserEntity;
import com.cems.server.repository.UserRepo;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

import java.util.NoSuchElementException;
import java.util.UUID;

@Service
public class UserStatusService {
//
//    private final UserRepo userRepo;
//
//    public UserStatusService(UserRepo userRepo) {
//        this.userRepo = userRepo;
//    }
//
//    @Transactional
//    public void disable(UUID userId) {
//        findUser(userId).disable();
//    }
//
//    @Transactional
//    public void enable(UUID userId) {
//        findUser(userId).enable();
//    }
//
//    private UserEntity findUser(UUID userId) {
//        return userRepo.findById(userId)
//                .orElseThrow(() -> new NoSuchElementException("User not found"));
//    }
}
