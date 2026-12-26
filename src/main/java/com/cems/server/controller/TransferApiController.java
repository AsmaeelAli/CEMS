package com.cems.server.controller;

import com.cems.server.model.dto.TransferReceiptDto;
import com.cems.server.model.dto.TransferRequestDto;
import com.cems.server.usecase.account.AccountTransferService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/transfers")
public class TransferApiController {

    private final AccountTransferService accountTransferService;

    public TransferApiController(AccountTransferService accountTransferService) {
        this.accountTransferService = accountTransferService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TransferReceiptDto transfer(@Valid @RequestBody TransferRequestDto request) {
        return accountTransferService.execute(request.receiverAlias(), request.amount());
    }
}
