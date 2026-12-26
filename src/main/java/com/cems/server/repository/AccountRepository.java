package com.cems.server.repository;

import com.cems.server.model.entity.AccountEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface AccountRepository extends JpaRepository<AccountEntity, UUID> {

    Optional<AccountEntity> findByUserId(UUID userId);

    Optional<AccountEntity> findByAlias(String alias);

    boolean existsByUserId(UUID userId);

    boolean existsByAlias(String alias);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT a FROM AccountEntity a WHERE a.id = :id")
    Optional<AccountEntity> findByIdForUpdate(@Param("id") UUID id);

    @Query("SELECT a.id FROM AccountEntity a WHERE a.alias = :alias")
    Optional<UUID> findIdByAlias(@Param("alias") String alias);

    @Query("SELECT a.id FROM AccountEntity a WHERE a.userId = :userId")
    Optional<UUID> findIdByUserId(@Param("userId") UUID userId);
}
