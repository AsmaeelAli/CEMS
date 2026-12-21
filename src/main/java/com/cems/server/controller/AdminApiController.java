package com.cems.server.controller;

import com.cems.server.common.UserStatus;
import com.cems.server.model.dto.PageResponse;
import com.cems.server.model.dto.UserSummaryResponse;
import com.cems.server.usecase.admin.ListUsersService;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Set;

@RestController
@RequestMapping("/api/admins")
public class AdminApiController {

    private static final Set<String> SORTABLE_FIELDS = Set.of("name", "email", "createdAt", "status");

    private final ListUsersService listUsersService;

    public AdminApiController(ListUsersService listUsersService) {
        this.listUsersService = listUsersService;
    }

    @GetMapping
    public PageResponse<UserSummaryResponse> listUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "8") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "DESC") Sort.Direction direction,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) UserStatus status
    ) {
        page = Math.max(page, 0);
        size = Math.max(1, Math.min(size, 50));

        // Only whitelisted fields can be used for sorting (never expose password, etc.)
        if (!SORTABLE_FIELDS.contains(sortBy)) {
            throw new IllegalArgumentException("Unsupported sort field: " + sortBy);
        }
        // Limit keyword length so nobody sends a huge LIKE pattern
        if (keyword != null && keyword.length() > 100) {
            throw new IllegalArgumentException("Keyword is too long");
        }

        return listUsersService.execute(page, size, sortBy, direction, keyword, status);
    }
}
