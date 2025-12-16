package com.example.atm.service;

import com.example.atm.dto.AccountDto;
import com.example.atm.exception.NotFoundException;
import com.example.atm.model.Account;
import com.example.atm.repository.AccountRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AccountService {

    private final AccountRepository accountRepository;

    public AccountService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    @Transactional(readOnly = true)
    public List<AccountDto> getAccounts(Long userId) {
        return accountRepository.findByUserId(userId).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public AccountDto getBalance(Long userId, Long accountId) {
        Account account = accountRepository.findById(accountId)
                .filter(a -> a.getUser().getId().equals(userId))
                .orElseThrow(() -> new NotFoundException("Account not found"));
        return toDto(account);
    }

    private AccountDto toDto(Account account) {
        return new AccountDto(account.getId(), account.getType().name(), account.getBalance(), account.getCurrency());
    }
}
