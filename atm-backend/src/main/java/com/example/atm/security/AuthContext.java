package com.example.atm.security;

import org.springframework.stereotype.Component;

@Component
public class AuthContext {
    private static final ThreadLocal<Long> USER_ID = new ThreadLocal<>();
    private static final ThreadLocal<String> CARD_NUMBER = new ThreadLocal<>();

    public void set(Long userId, String cardNumber) {
        USER_ID.set(userId);
        CARD_NUMBER.set(cardNumber);
    }

    public Long getUserId() {
        return USER_ID.get();
    }

    public String getCardNumber() {
        return CARD_NUMBER.get();
    }

    public void clear() {
        USER_ID.remove();
        CARD_NUMBER.remove();
    }
}
