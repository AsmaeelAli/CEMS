package com.cems.server.repository;

import com.cems.server.common.UserStatus;
import com.cems.server.model.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRepo extends JpaRepository<UserEntity, UUID>, JpaSpecificationExecutor<UserEntity> {

    boolean existsByEmail(String email);

    Optional<UserEntity> findByEmail(String email);

    boolean existsByIdAndStatus(UUID id, UserStatus status);

    boolean existsByPhone(String phone);

    // EmailNot leaves the owner of the site wallet out of the numbers
    long countByStatusAndEmailNot(UserStatus status, String email);

    long countByCreatedAtGreaterThanEqualAndEmailNot(LocalDateTime start, String email);
}
