package com.example.atm.service;

import com.example.atm.dto.AccountDto;
import com.example.atm.dto.LoginResponse;
import com.example.atm.dto.UserDto;
import com.example.atm.exception.UnauthorizedException;
import com.example.atm.model.Account;
import com.example.atm.model.Card;
import com.example.atm.model.CardStatus;
import com.example.atm.repository.AccountRepository;
import com.example.atm.repository.CardRepository;
import com.example.atm.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AuthService {

    private final CardRepository cardRepository;
    private final AccountRepository accountRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(CardRepository cardRepository,
                       AccountRepository accountRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService) {
        this.cardRepository = cardRepository;
        this.accountRepository = accountRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public LoginResponse login(String cardNumber, String pin) {
        Card card = cardRepository.findByCardNumber(cardNumber)
                .orElseThrow(() -> new UnauthorizedException("Invalid credentials"));

        if (card.getStatus() == CardStatus.DISABLED) {
            throw new UnauthorizedException("Card disabled");
        }

        Instant now = Instant.now();
        if (card.getLockedUntil() != null && now.isBefore(card.getLockedUntil())) {
            throw new UnauthorizedException("Card locked. Try again later.");
        }

        if (!passwordEncoder.matches(pin, card.getPinHash())) {
            int attempts = card.getFailedAttempts() + 1;
            card.setFailedAttempts(attempts);
            if (attempts >= 5) {
                card.setLockedUntil(now.plus(15, ChronoUnit.MINUTES));
                card.setStatus(CardStatus.LOCKED);
            }
            cardRepository.save(card);
            throw new UnauthorizedException("Invalid credentials");
        }

        card.setFailedAttempts(0);
        card.setLockedUntil(null);
        card.setStatus(CardStatus.ACTIVE);
        cardRepository.save(card);

        List<AccountDto> accounts = accountRepository.findByUserId(card.getUser().getId())
                .stream()
                .map(this::toAccountDto)
                .collect(Collectors.toList());

        UserDto userDto = new UserDto(card.getUser().getId(), card.getUser().getFullName());
        String token = jwtService.generateToken(card.getUser().getId(), card.getCardNumber());
        return new LoginResponse(token, userDto, accounts);
    }

    private AccountDto toAccountDto(Account account) {
        return new AccountDto(account.getId(), account.getType().name(), account.getBalance(), account.getCurrency());
    }
}
