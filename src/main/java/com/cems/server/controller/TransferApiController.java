package com.cems.server.controller;

import com.cems.server.common.TransferDirection;
import com.cems.server.model.dto.AccountTransferDto;
import com.cems.server.model.dto.PageResponse;
import com.cems.server.model.dto.TransferFeeDto;
import com.cems.server.model.dto.TransferReceiptDto;
import com.cems.server.model.dto.TransferRequestDto;
import com.cems.server.usecase.account.AccountTransferService;
import com.cems.server.usecase.account.GetTransferFeeService;
import com.cems.server.usecase.account.ListAccountTransfersService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/transfers")
public class TransferApiController {

    private final AccountTransferService accountTransferService;
    private final ListAccountTransfersService listAccountTransfersService;
    private final GetTransferFeeService getTransferFeeService;

    public TransferApiController(AccountTransferService accountTransferService,
                                 ListAccountTransfersService listAccountTransfersService,
                                 GetTransferFeeService getTransferFeeService) {
        this.accountTransferService = accountTransferService;
        this.listAccountTransfersService = listAccountTransfersService;
        this.getTransferFeeService = getTransferFeeService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TransferReceiptDto transfer(@Valid @RequestBody TransferRequestDto request) {
        return accountTransferService.execute(request.receiverAlias(), request.amount());
    }

    // Shown to the sender before confirming. It saves nothing.
    @GetMapping("/fee")
    public TransferFeeDto getFee(@RequestParam BigDecimal amount) {
        return getTransferFeeService.execute(amount);
    }

    // The signed-in user's own transfers. Without a direction it returns both.
    @GetMapping
    public PageResponse<AccountTransferDto> listTransfers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "8") int size,
            @RequestParam(required = false) TransferDirection direction
    ) {
        page = Math.max(page, 0);
        size = Math.max(1, Math.min(size, 50));

        return listAccountTransfersService.execute(page, size, direction);
    }
}
