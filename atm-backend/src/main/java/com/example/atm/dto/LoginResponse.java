package com.example.atm.dto;

import java.util.List;

public class LoginResponse {
    private String accessToken;
    private UserDto user;
    private List<AccountDto> accounts;

    public LoginResponse() {
    }

    public LoginResponse(String accessToken, UserDto user, List<AccountDto> accounts) {
        this.accessToken = accessToken;
        this.user = user;
        this.accounts = accounts;
    }

    public String getAccessToken() {
        return accessToken;
    }

    public void setAccessToken(String accessToken) {
        this.accessToken = accessToken;
    }

    public UserDto getUser() {
        return user;
    }

    public void setUser(UserDto user) {
        this.user = user;
    }

    public List<AccountDto> getAccounts() {
        return accounts;
    }

    public void setAccounts(List<AccountDto> accounts) {
        this.accounts = accounts;
    }
}
