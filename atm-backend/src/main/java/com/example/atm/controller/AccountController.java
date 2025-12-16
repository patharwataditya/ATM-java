package com.example.atm.controller;

import com.example.atm.dto.AccountDto;
import com.example.atm.security.AuthContext;
import com.example.atm.service.AccountService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/accounts")
public class AccountController {

    private final AccountService accountService;
    private final AuthContext authContext;

    public AccountController(AccountService accountService, AuthContext authContext) {
        this.accountService = accountService;
        this.authContext = authContext;
    }

    @GetMapping
    public ResponseEntity<List<AccountDto>> listAccounts() {
        return ResponseEntity.ok(accountService.getAccounts(authContext.getUserId()));
    }

    @GetMapping("/{id}/balance")
    public ResponseEntity<AccountDto> balance(@PathVariable Long id) {
        return ResponseEntity.ok(accountService.getBalance(authContext.getUserId(), id));
    }
}
