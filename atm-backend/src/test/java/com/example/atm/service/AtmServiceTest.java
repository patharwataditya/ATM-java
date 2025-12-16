package com.example.atm.service;

import com.example.atm.exception.BadRequestException;
import com.example.atm.model.Account;
import com.example.atm.repository.AccountRepository;
import com.example.atm.repository.TransactionRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@SpringBootTest
@ActiveProfiles("test")
class AtmServiceTest {

    @Autowired
    private AtmService atmService;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    @Test
    @Transactional
    void withdrawShouldDecreaseBalanceAndCreateTransaction() {
        Account before = accountRepository.findById(1L).orElseThrow();
        BigDecimal start = before.getBalance();
        atmService.withdraw(1L, 1L, new BigDecimal("100.00"));
        Account after = accountRepository.findById(1L).orElseThrow();
        Assertions.assertEquals(start.subtract(new BigDecimal("100.00")), after.getBalance());
        Assertions.assertFalse(transactionRepository.findRecentByAccount(1L, org.springframework.data.domain.PageRequest.of(0, 10)).isEmpty());
    }

    @Test
    @Transactional
    void transferShouldMoveFunds() {
        Account fromBefore = accountRepository.findById(1L).orElseThrow();
        Account toBefore = accountRepository.findById(2L).orElseThrow();
        atmService.transfer(1L, 1L, 2L, new BigDecimal("200.00"));
        Account fromAfter = accountRepository.findById(1L).orElseThrow();
        Account toAfter = accountRepository.findById(2L).orElseThrow();
        Assertions.assertEquals(fromBefore.getBalance().subtract(new BigDecimal("200.00")), fromAfter.getBalance());
        Assertions.assertEquals(toBefore.getBalance().add(new BigDecimal("200.00")), toAfter.getBalance());
    }

    @Test
    @Transactional
    void withdrawInsufficientFundsThrows() {
        Assertions.assertThrows(BadRequestException.class, () ->
                atmService.withdraw(1L, 1L, new BigDecimal("1000000.00")));
    }
}
