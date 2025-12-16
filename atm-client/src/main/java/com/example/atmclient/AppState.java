package com.example.atmclient;

import com.example.atmclient.model.AccountDto;
import com.example.atmclient.model.UserDto;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public class AppState {
    private String token;
    private UserDto user;
    private List<AccountDto> accounts = new ArrayList<>();
    private Instant lastActivity = Instant.now();

    public void setSession(String token, UserDto user, List<AccountDto> accounts) {
        this.token = token;
        this.user = user;
        this.accounts = new ArrayList<>(accounts);
        touch();
    }

    public void clear() {
        this.token = null;
        this.user = null;
        this.accounts.clear();
    }

    public String getToken() {
        return token;
    }

    public UserDto getUser() {
        return user;
    }

    public List<AccountDto> getAccounts() {
        return accounts;
    }

    public Instant getLastActivity() {
        return lastActivity;
    }

    public void updateAccount(AccountDto accountDto) {
        for (int i = 0; i < accounts.size(); i++) {
            if (accounts.get(i).getId().equals(accountDto.getId())) {
                accounts.set(i, accountDto);
                return;
            }
        }
        accounts.add(accountDto);
    }

    public void touch() {
        this.lastActivity = Instant.now();
    }
}
