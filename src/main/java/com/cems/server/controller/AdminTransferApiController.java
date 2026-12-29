package com.cems.server.controller;

import com.cems.server.model.dto.PageResponse;
import com.cems.server.model.dto.TransferSummaryDto;
import com.cems.server.usecase.admin.ListTransfersService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

// Read-only: a transfer record never changes after it is created
@RestController
@RequestMapping("/api/admins/transfers")
public class AdminTransferApiController {

    private final ListTransfersService listTransfersService;

    public AdminTransferApiController(ListTransfersService listTransfersService) {
        this.listTransfersService = listTransfersService;
    }

    @GetMapping
    public PageResponse<TransferSummaryDto> listTransfers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "8") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to
    ) {
        page = Math.max(page, 0);
        size = Math.max(1, Math.min(size, 50));

        // Limit keyword length so nobody sends a huge LIKE pattern
        if (keyword != null && keyword.length() > 100) {
            throw new IllegalArgumentException("Keyword is too long");
        }
        if (from != null && to != null && from.isAfter(to)) {
            throw new IllegalArgumentException("The start date is after the end date");
        }

        return listTransfersService.execute(page, size, keyword, from, to);
    }
}

