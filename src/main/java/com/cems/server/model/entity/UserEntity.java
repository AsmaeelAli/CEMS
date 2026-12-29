package com.cems.server.model.entity;

import com.cems.server.common.Roles;
import com.cems.server.common.UserStatus;
import com.cems.server.exception.ConflictException;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "USERS")
public class UserEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @NotBlank
    @Column(nullable = false)
    private String name;

    @NotBlank
    @Column(nullable = false)
    private String password;

    @NotBlank
    @Column(nullable = false, unique = true)
    private String email;

    @Column(name = "phone", unique = true ,nullable = false, length = 14)
    private String phone;

    @NotNull
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private Roles role;

    @NotNull
    @Column(name = "created_at" , nullable = false)
    private LocalDateTime createdAt;

    @NotNull
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private UserStatus status;

    public UserEntity() {
    }

    public UserEntity(String name, String password, String email, String phone, Roles role, LocalDateTime createdAt, UserStatus status) {
        this.name = name;
        this.password = password;
        this.email = email;
        this.phone = phone;
        this.role = role;
        this.createdAt = createdAt;
        this.status = status;
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getPassword() {
        return password;
    }

    public String getEmail() {
        return email;
    }

    public Roles getRole() {
        return role;
    }

    public UserStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public void setName(String name) {
        this.name = name;
    }

    // PENDING_VERIFICATION or DISABLED -> ACTIVE
    public void activate() {
        if (this.status == UserStatus.ACTIVE) {
            throw new ConflictException("User is already active");
        }
        this.status = UserStatus.ACTIVE;
    }

    // PENDING_VERIFICATION or ACTIVE -> DISABLED
    public void disable() {
        if (this.status == UserStatus.DISABLED) {
            throw new ConflictException("User is already disabled");
        }
        this.status = UserStatus.DISABLED;
    }

    // USER -> ADMIN
    public void promoteToAdmin() {
        if (this.role == Roles.ADMIN) {
            throw new ConflictException("User is already an admin");
        }
        this.role = Roles.ADMIN;
    }

}
