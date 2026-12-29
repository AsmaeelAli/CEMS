package com.cems.server.model.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.ColumnDefault;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "TRANSFERS")
public class TransferEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "from_account_id", nullable = false, updatable = false)
    private UUID fromAccountId;

    @Column(name = "to_account_id", nullable = false, updatable = false)
    private UUID toAccountId;

    @Column(nullable = false, updatable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    // Paid by the sender on top of the amount. The default fills the transfers made before fees existed.
    @Column(nullable = false, updatable = false, precision = 19, scale = 2)
    @ColumnDefault("0")
    private BigDecimal fee;

    @Column(nullable = false, updatable = false, length = 3)
    private String currency;

    // Aliases are copied at transfer time because an account can change its alias later
    @Column(name = "from_alias", updatable = false, length = 30)
    private String fromAlias;

    @Column(name = "to_alias", nullable = false, updatable = false, length = 30)
    private String toAlias;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    protected TransferEntity() {
    }

    public TransferEntity(UUID fromAccountId, UUID toAccountId, BigDecimal amount, BigDecimal fee,
                          String currency, String fromAlias, String toAlias) {
        this.fromAccountId = fromAccountId;
        this.toAccountId = toAccountId;
        this.amount = amount;
        this.fee = fee;
        this.currency = currency;
        this.fromAlias = fromAlias;
        this.toAlias = toAlias;
        this.createdAt = LocalDateTime.now();
    }

    public UUID getId() {
        return id;
    }

    public UUID getFromAccountId() {
        return fromAccountId;
    }

    public UUID getToAccountId() {
        return toAccountId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public BigDecimal getFee() {
        return fee;
    }

    public String getCurrency() {
        return currency;
    }

    public String getFromAlias() {
        return fromAlias;
    }

    public String getToAlias() {
        return toAlias;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
