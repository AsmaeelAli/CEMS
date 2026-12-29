package com.cems.server.config;

import com.cems.server.model.dto.RegisterRequestDto;
import com.cems.server.usecase.admin.CreateAdminService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

// Runs once on every startup, after the application context is ready
@Component
public class AdminSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminSeeder.class);

    private final CreateAdminService createAdminService;
    private final RegisterRequestDto admin;

    public AdminSeeder(CreateAdminService createAdminService,
                       @Value("${app.admin.name}") String name,
                       @Value("${app.admin.phone}") String phone,
                       @Value("${app.admin.email}") String email,
                       @Value("${app.admin.password}") String password) {
        this.createAdminService = createAdminService;
        this.admin = new RegisterRequestDto(name, phone, email, password);
    }

    @Override
    public void run(ApplicationArguments args) {
        if (admin.email().isBlank() || admin.password().isBlank()) {
            log.warn("Admin seeding skipped: ADMIN_EMAIL or ADMIN_PASSWORD is not set");
            return;
        }
        boolean created = createAdminService.execute(admin);
        log.info(created ? "Admin account created" : "Admin seeding skipped: the email is already registered");
    }
}
