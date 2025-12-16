package com.example.atmclient.ui;

import com.example.atmclient.AppState;
import com.example.atmclient.model.AccountDto;
import com.example.atmclient.net.ApiClient;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class BalanceView {
    private final ApiClient apiClient;
    private final AppState appState;
    private final com.example.atmclient.ViewRouter router;

    public BalanceView(ApiClient apiClient, AppState appState, com.example.atmclient.ViewRouter router) {
        this.apiClient = apiClient;
        this.appState = appState;
        this.router = router;
    }

    public Parent getView() {
        VBox box = new VBox(12);
        box.setPadding(new Insets(20));
        box.setAlignment(Pos.TOP_LEFT);

        Button back = new Button("← Back");
        back.setOnAction(e -> router.showMenu());

        Label title = new Label("Account Balances");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        ListView<String> listView = new ListView<>();
        listView.setPrefHeight(250);
        populateList(listView, appState.getAccounts());

        Button refreshButton = new Button("Refresh");
        refreshButton.setOnAction(e -> refresh(listView, refreshButton));

        HBox header = new HBox(10, back, title, refreshButton);
        header.setAlignment(Pos.CENTER_LEFT);

        box.getChildren().addAll(header, listView);
        return box;
    }

    private void populateList(ListView<String> listView, List<AccountDto> accounts) {
        listView.getItems().setAll(accounts.stream()
                .map(a -> String.format("%s #%d - %s %s", formatType(a.getType()), a.getId(), a.getBalance().setScale(2), a.getCurrency()))
                .collect(Collectors.toList()));
    }

    private String formatType(String type) {
        return type.charAt(0) + type.substring(1).toLowerCase();
    }

    private void refresh(ListView<String> listView, Button refreshButton) {
        refreshButton.setDisable(true);
        Task<AccountDto[]> task = new Task<>() {
            @Override
            protected AccountDto[] call() {
                return apiClient.fetchAccounts().toArray(new AccountDto[0]);
            }
        };
        task.setOnSucceeded(e -> {
            List<AccountDto> accounts = Arrays.asList(task.getValue());
            appState.setSession(appState.getToken(), appState.getUser(), accounts);
            populateList(listView, accounts);
            refreshButton.setDisable(false);
        });
        task.setOnFailed(e -> {
            refreshButton.setDisable(false);
            UiUtils.showError("Could not refresh accounts");
        });
        new Thread(task).start();
    }
}
