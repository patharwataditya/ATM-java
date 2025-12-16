package com.example.atm.controller;

import com.example.atm.dto.AccountDto;
import com.example.atm.dto.DepositRequest;
import com.example.atm.dto.TransferRequest;
import com.example.atm.dto.WithdrawRequest;
import com.example.atm.security.AuthContext;
import com.example.atm.service.AtmService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/atm")
public class AtmController {

    private final AtmService atmService;
    private final AuthContext authContext;

    public AtmController(AtmService atmService, AuthContext authContext) {
        this.atmService = atmService;
        this.authContext = authContext;
    }

    @PostMapping("/withdraw")
    public ResponseEntity<AccountDto> withdraw(@Valid @RequestBody WithdrawRequest request) {
        AccountDto dto = atmService.withdraw(authContext.getUserId(), request.getAccountId(), request.getAmount());
        return ResponseEntity.ok(dto);
    }

    @PostMapping("/deposit")
    public ResponseEntity<AccountDto> deposit(@Valid @RequestBody DepositRequest request) {
        AccountDto dto = atmService.deposit(authContext.getUserId(), request.getAccountId(), request.getAmount());
        return ResponseEntity.ok(dto);
    }

    @PostMapping("/transfer")
    public ResponseEntity<Void> transfer(@Valid @RequestBody TransferRequest request) {
        atmService.transfer(authContext.getUserId(), request.getFromAccountId(), request.getToAccountId(), request.getAmount());
        return ResponseEntity.ok().build();
    }
}
