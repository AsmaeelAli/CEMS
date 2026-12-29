package com.cems.server.controller;

import com.cems.server.model.dto.AccountResponseDto;
import com.cems.server.usecase.admin.GetSiteWalletService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// Read-only on purpose: nobody can move money out of the site wallet
@RestController
@RequestMapping("/api/admins/site-wallet")
public class AdminSiteWalletApiController {

    private final GetSiteWalletService getSiteWalletService;

    public AdminSiteWalletApiController(GetSiteWalletService getSiteWalletService) {
        this.getSiteWalletService = getSiteWalletService;
    }

    @GetMapping
    public AccountResponseDto getSiteWallet() {
        return getSiteWalletService.execute();
    }
}
