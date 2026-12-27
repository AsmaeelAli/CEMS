package com.cems.server.model.entity;

import com.cems.server.exception.BusinessRuleException;
import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "ACCOUNTS")
public class AccountEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "user_id", nullable = false, unique = true)
    private UUID userId;

    @Column(nullable = false, precision = 19, scale = 2)
    @DecimalMin(value = "0.00")
    private BigDecimal balance = BigDecimal.ZERO;

    @Column(length = 3, nullable = false)
    private String currency;

    @Column(unique = true, length = 30)
    @Size(min = 5, max = 30)
    private String alias;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    public AccountEntity() {
    }

    public AccountEntity(UUID userId, BigDecimal balance, String alias, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.userId = userId;
        this.balance = balance;
        this.alias = alias;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.currency = "JOD";
    }

    public UUID getId() {
        return id;
    }

    public UUID getUserId() {
        return userId;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public String getCurrency() {
        return currency;
    }

    public String getAlias() {
        return alias;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void debit(BigDecimal amount) {
        // compareTo, not equals: 2.0 and 2.00 are equal for money
        if (balance.compareTo(amount) < 0) {
            throw new BusinessRuleException("Insufficient funds");
        }
        balance = balance.subtract(amount);
        updatedAt = LocalDateTime.now();
    }

    public void credit(BigDecimal amount) {
        balance = balance.add(amount);
        updatedAt = LocalDateTime.now();
    }


    public void changeAlias(String alias) {
        this.alias = alias;
        this.updatedAt = LocalDateTime.now();
    }
}
