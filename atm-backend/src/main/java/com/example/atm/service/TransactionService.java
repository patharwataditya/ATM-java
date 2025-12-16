package com.example.atm.service;

import com.example.atm.dto.TransactionDto;
import com.example.atm.model.Account;
import com.example.atm.model.TransactionRecord;
import com.example.atm.model.TransactionStatus;
import com.example.atm.model.TransactionType;
import com.example.atm.repository.TransactionRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;

    public TransactionService(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    public TransactionRecord log(TransactionType type, BigDecimal amount, String currency, Account from, Account to, TransactionStatus status, String description) {
        TransactionRecord record = new TransactionRecord();
        record.setType(type);
        record.setAmount(amount);
        record.setCurrency(currency);
        record.setFromAccount(from);
        record.setToAccount(to);
        record.setStatus(status);
        record.setDescription(description);
        return transactionRepository.save(record);
    }

    @org.springframework.transaction.annotation.Transactional(readOnly = true)
    public List<TransactionDto> getRecent(Long accountId, int limit) {
        return transactionRepository.findRecentByAccount(accountId, PageRequest.of(0, limit))
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    private TransactionDto toDto(TransactionRecord record) {
        Long fromId = record.getFromAccount() != null ? record.getFromAccount().getId() : null;
        Long toId = record.getToAccount() != null ? record.getToAccount().getId() : null;
        return new TransactionDto(record.getId(), record.getType().name(), record.getAmount(), record.getCurrency(), fromId, toId, record.getStatus().name(), record.getCreatedAt(), record.getDescription());
    }
}
