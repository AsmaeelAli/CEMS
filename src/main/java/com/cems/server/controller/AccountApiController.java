package com.cems.server.controller;

import com.cems.server.model.dto.AccountResponseDto;
import com.cems.server.usecase.account.GetAccountService;
import com.cems.server.usecase.account.OpenAccountStreamService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@RestController
@RequestMapping("/api/accounts")
public class AccountApiController {

    private final GetAccountService getAccountService;
    private final OpenAccountStreamService openAccountStreamService;

    public AccountApiController(GetAccountService getAccountService,
                                OpenAccountStreamService openAccountStreamService) {
        this.getAccountService = getAccountService;
        this.openAccountStreamService = openAccountStreamService;
    }

    @GetMapping("/me")
    public AccountResponseDto me() {
        return getAccountService.execute();
    }

    @GetMapping(value = "/me/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter stream() {
        return openAccountStreamService.execute();
    }
}
