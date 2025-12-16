package com.example.atm.controller;

import com.example.atm.dto.TransactionDto;
import com.example.atm.exception.NotFoundException;
import com.example.atm.repository.AccountRepository;
import com.example.atm.security.AuthContext;
import com.example.atm.service.TransactionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/transactions")
public class TransactionController {

    private final TransactionService transactionService;
    private final AccountRepository accountRepository;
    private final AuthContext authContext;

    public TransactionController(TransactionService transactionService, AccountRepository accountRepository, AuthContext authContext) {
        this.transactionService = transactionService;
        this.accountRepository = accountRepository;
        this.authContext = authContext;
    }

    @GetMapping
    public ResponseEntity<List<TransactionDto>> list(@RequestParam Long accountId, @RequestParam(defaultValue = "20") int limit) {
        accountRepository.findByIdAndUserId(accountId, authContext.getUserId())
                .orElseThrow(() -> new NotFoundException("Account not found"));
        return ResponseEntity.ok(transactionService.getRecent(accountId, Math.min(limit, 50)));
    }
}
