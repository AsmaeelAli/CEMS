package com.cems.server.controller;

import com.cems.server.model.dto.DailyTransfersDto;
import com.cems.server.model.dto.UserStatsDto;
import com.cems.server.usecase.admin.GetDailyTransfersService;
import com.cems.server.usecase.admin.GetUserStatsService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/admins/stats")
public class AdminStatsApiController {

    private final GetUserStatsService getUserStatsService;
    private final GetDailyTransfersService getDailyTransfersService;

    public AdminStatsApiController(GetUserStatsService getUserStatsService,
                                   GetDailyTransfersService getDailyTransfersService) {
        this.getUserStatsService = getUserStatsService;
        this.getDailyTransfersService = getDailyTransfersService;
    }

    @GetMapping("/users")
    public UserStatsDto userStats() {
        return getUserStatsService.execute();
    }

    @GetMapping("/transfers")
    public List<DailyTransfersDto> dailyTransfers(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to
    ) {
        if (from.isAfter(to)) {
            throw new IllegalArgumentException("The start date is after the end date");
        }
        return getDailyTransfersService.execute(from, to);
    }
}
