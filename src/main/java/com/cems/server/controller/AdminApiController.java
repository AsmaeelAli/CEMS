package com.cems.server.controller;

import com.cems.server.common.UserStatus;
import com.cems.server.model.dto.PageResponse;
import com.cems.server.model.dto.UpdateUserStatusRequest;
import com.cems.server.model.dto.UserDetailsResponseDto;
import com.cems.server.model.dto.UserSummaryResponse;
import com.cems.server.usecase.admin.GetUserDetailsService;
import com.cems.server.usecase.admin.ListUsersService;
import com.cems.server.usecase.admin.UpdateUserStatusService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.Set;
import java.util.UUID;

@RestController
@RequestMapping("/api/admins")
public class AdminApiController {

    private static final Set<String> SORTABLE_FIELDS = Set.of("name", "email", "createdAt", "status");

    private final ListUsersService listUsersService;
    private final UpdateUserStatusService updateUserStatusService;
    private final GetUserDetailsService getUserDetailsService;

    public AdminApiController(UpdateUserStatusService updateUserStatusService,
                              ListUsersService listUsersService,
                              GetUserDetailsService getUserDetailsService) {
        this.listUsersService = listUsersService;
        this.updateUserStatusService = updateUserStatusService;
        this.getUserDetailsService = getUserDetailsService;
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

    @GetMapping("/{id}")
    public UserDetailsResponseDto getUser(@PathVariable UUID id) {
        return getUserDetailsService.execute(id);
    }

    @PatchMapping("/{id}/status")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void updateStatus(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateUserStatusRequest request
    ) {
        updateUserStatusService.execute(id, request.status());
    }
}
