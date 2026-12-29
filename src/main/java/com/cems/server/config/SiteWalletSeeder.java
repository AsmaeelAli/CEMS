package com.cems.server.config;

import com.cems.server.usecase.admin.CreateSiteWalletService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

// Runs on every startup, and creates the wallet only the first time
@Component
public class SiteWalletSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(SiteWalletSeeder.class);

    private final CreateSiteWalletService createSiteWalletService;

    public SiteWalletSeeder(CreateSiteWalletService createSiteWalletService) {
        this.createSiteWalletService = createSiteWalletService;
    }

    @Override
    public void run(ApplicationArguments args) {
        boolean created = createSiteWalletService.execute();
        log.info(created ? "Site wallet created" : "Site wallet already exists");
    }
}
