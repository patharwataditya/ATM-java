package com.example.atmclient.net;

import com.example.atmclient.model.AccountDto;
import com.example.atmclient.model.LoginResponse;
import com.example.atmclient.model.TransactionDto;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Map;

public class ApiClient {
    private final String baseUrl;
    private final HttpClient httpClient;
    private final ObjectMapper mapper;
    private String token;

    public ApiClient(String baseUrl) {
        this.baseUrl = baseUrl;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build();
        this.mapper = new ObjectMapper();
        this.mapper.configure(SerializationFeature.WRITE_BIGDECIMAL_AS_PLAIN, true);
    }

    public void setToken(String token) {
        this.token = token;
    }

    public LoginResponse login(String cardNumber, String pin) {
        Map<String, Object> payload = Map.of("cardNumber", cardNumber, "pin", pin);
        return post("/auth/login", payload, LoginResponse.class, false);
    }

    public List<AccountDto> fetchAccounts() {
        AccountDto[] accounts = get("/accounts", AccountDto[].class);
        return java.util.Arrays.asList(accounts);
    }

    public AccountDto withdraw(Long accountId, BigDecimal amount) {
        Map<String, Object> payload = Map.of("accountId", accountId, "amount", amount);
        return post("/atm/withdraw", payload, AccountDto.class, true);
    }

    public AccountDto deposit(Long accountId, BigDecimal amount) {
        Map<String, Object> payload = Map.of("accountId", accountId, "amount", amount);
        return post("/atm/deposit", payload, AccountDto.class, true);
    }

    public void transfer(Long fromAccountId, Long toAccountId, BigDecimal amount) {
        Map<String, Object> payload = Map.of("fromAccountId", fromAccountId, "toAccountId", toAccountId, "amount", amount);
        post("/atm/transfer", payload, Void.class, true);
    }

    public List<TransactionDto> transactions(Long accountId, int limit) {
        TransactionDto[] transactions = get("/transactions?accountId=" + accountId + "&limit=" + limit, TransactionDto[].class);
        return java.util.Arrays.asList(transactions);
    }

    private <T> T post(String path, Object body, Class<T> responseType, boolean withAuth) {
        try {
            String json = mapper.writeValueAsString(body);
            HttpRequest.Builder builder = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl + path))
                    .timeout(Duration.ofSeconds(10))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(json));
            if (withAuth && token != null) {
                builder.header("Authorization", "Bearer " + token);
            }
            HttpResponse<String> response = httpClient.send(builder.build(), HttpResponse.BodyHandlers.ofString());
            return handleResponse(response, responseType);
        } catch (IOException | InterruptedException e) {
            throw new ApiException(500, "Network error: " + e.getMessage());
        }
    }

    private <T> T get(String path, Class<T> responseType) {
        try {
            HttpRequest.Builder builder = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl + path))
                    .timeout(Duration.ofSeconds(10))
                    .GET();
            if (token != null) {
                builder.header("Authorization", "Bearer " + token);
            }
            HttpResponse<String> response = httpClient.send(builder.build(), HttpResponse.BodyHandlers.ofString());
            return handleResponse(response, responseType);
        } catch (IOException | InterruptedException e) {
            throw new ApiException(500, "Network error: " + e.getMessage());
        }
    }

    private <T> T handleResponse(HttpResponse<String> response, Class<T> responseType) throws IOException {
        int status = response.statusCode();
        if (status >= 200 && status < 300) {
            if (responseType == Void.class) {
                return null;
            }
            if (responseType.isArray()) {
                return mapper.readValue(response.body(), responseType);
            }
            return mapper.readValue(response.body(), responseType);
        }
        String message = "Unexpected error";
        try {
            ErrorPayload payload = mapper.readValue(response.body(), ErrorPayload.class);
            if (payload.getMessages() != null && !payload.getMessages().isEmpty()) {
                message = String.join("; ", payload.getMessages());
            }
        } catch (Exception ignored) {
            if (response.body() != null && !response.body().isBlank()) {
                message = response.body();
            }
        }
        throw new ApiException(status, message);
    }

    public static class ErrorPayload {
        private java.util.List<String> messages;

        public java.util.List<String> getMessages() {
            return messages;
        }

        public void setMessages(java.util.List<String> messages) {
            this.messages = messages;
        }
    }
}
