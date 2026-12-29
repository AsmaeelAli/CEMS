package com.cems.server.usecase.account;

import com.cems.server.security.AuthenticatedUser;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@Service
public class OpenAccountStreamService {

    private final AccountStreamRegistry accountStreamRegistry;

    public OpenAccountStreamService(AccountStreamRegistry accountStreamRegistry) {
        this.accountStreamRegistry = accountStreamRegistry;
    }

    // No database call here: the request stays open for minutes and would hold its connection
    public SseEmitter execute() {
        // The owner comes from the token, so a user can only ever listen to their own account
        AuthenticatedUser user = (AuthenticatedUser) SecurityContextHolder
                .getContext().getAuthentication().getPrincipal();

        return accountStreamRegistry.open(user.id());
    }
}
