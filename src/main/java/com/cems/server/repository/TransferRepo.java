package com.cems.server.repository;

import com.cems.server.model.entity.TransferEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface TransferRepo extends JpaRepository<TransferEntity, UUID>, JpaSpecificationExecutor<TransferEntity> {
}
