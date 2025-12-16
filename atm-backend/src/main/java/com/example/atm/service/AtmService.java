package com.example.atm.service;

import com.example.atm.dto.AccountDto;
import com.example.atm.exception.BadRequestException;
import com.example.atm.exception.NotFoundException;
import com.example.atm.model.Account;
import com.example.atm.model.TransactionStatus;
import com.example.atm.model.TransactionType;
import com.example.atm.repository.AccountRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class AtmService {

    private final AccountRepository accountRepository;
    private final TransactionService transactionService;

    public AtmService(AccountRepository accountRepository, TransactionService transactionService) {
        this.accountRepository = accountRepository;
        this.transactionService = transactionService;
    }

    @Transactional
    public AccountDto withdraw(Long userId, Long accountId, BigDecimal amount) {
        Account account = accountRepository.findByIdForUpdate(accountId)
                .filter(a -> a.getUser().getId().equals(userId))
                .orElseThrow(() -> new NotFoundException("Account not found"));

        if (account.getBalance().compareTo(amount) < 0) {
            throw new BadRequestException("Insufficient funds");
        }

        account.setBalance(account.getBalance().subtract(amount));
        accountRepository.save(account);
        transactionService.log(TransactionType.WITHDRAW, amount, account.getCurrency(), account, null, TransactionStatus.SUCCESS, "ATM withdrawal");
        return toDto(account);
    }

    @Transactional
    public AccountDto deposit(Long userId, Long accountId, BigDecimal amount) {
        Account account = accountRepository.findByIdForUpdate(accountId)
                .filter(a -> a.getUser().getId().equals(userId))
                .orElseThrow(() -> new NotFoundException("Account not found"));

        account.setBalance(account.getBalance().add(amount));
        accountRepository.save(account);
        transactionService.log(TransactionType.DEPOSIT, amount, account.getCurrency(), null, account, TransactionStatus.SUCCESS, "ATM deposit");
        return toDto(account);
    }

    @Transactional
    public void transfer(Long userId, Long fromAccountId, Long toAccountId, BigDecimal amount) {
        if (fromAccountId.equals(toAccountId)) {
            throw new BadRequestException("Choose different accounts");
        }

        // lock accounts in stable order to avoid deadlocks
        Long firstId = fromAccountId < toAccountId ? fromAccountId : toAccountId;
        Long secondId = fromAccountId < toAccountId ? toAccountId : fromAccountId;

        Account first = accountRepository.findByIdForUpdate(firstId)
                .orElseThrow(() -> new NotFoundException("Account not found"));
        Account second = accountRepository.findByIdForUpdate(secondId)
                .orElseThrow(() -> new NotFoundException("Account not found"));

        Account from = fromAccountId.equals(first.getId()) ? first : second;
        Account to = toAccountId.equals(first.getId()) ? first : second;

        if (!from.getUser().getId().equals(userId)) {
            throw new BadRequestException("Cannot transfer from another user's account");
        }

        if (!from.getCurrency().equals(to.getCurrency())) {
            throw new BadRequestException("Currency mismatch");
        }

        if (from.getBalance().compareTo(amount) < 0) {
            throw new BadRequestException("Insufficient funds");
        }

        from.setBalance(from.getBalance().subtract(amount));
        to.setBalance(to.getBalance().add(amount));
        accountRepository.save(from);
        accountRepository.save(to);

        transactionService.log(TransactionType.TRANSFER, amount, from.getCurrency(), from, to, TransactionStatus.SUCCESS, "Transfer");
    }

    private AccountDto toDto(Account account) {
        return new AccountDto(account.getId(), account.getType().name(), account.getBalance(), account.getCurrency());
    }
}
