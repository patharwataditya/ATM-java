package com.example.atmclient.ui;

import com.example.atmclient.AppState;
import com.example.atmclient.model.AccountDto;
import com.example.atmclient.model.TransactionDto;
import com.example.atmclient.net.ApiClient;
import com.example.atmclient.net.ApiException;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.List;
import java.util.stream.Collectors;

public class HistoryView {
    private final ApiClient apiClient;
    private final AppState appState;
    private final com.example.atmclient.ViewRouter router;

    public HistoryView(ApiClient apiClient, AppState appState, com.example.atmclient.ViewRouter router) {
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

        Label title = new Label("Recent Transactions");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        ComboBox<AccountDto> accountCombo = new ComboBox<>();
        accountCombo.getItems().setAll(appState.getAccounts());
        accountCombo.setCellFactory(list -> new AccountCell());
        accountCombo.setButtonCell(new AccountCell());

        ListView<String> listView = new ListView<>();
        listView.setPrefHeight(300);

        Button load = new Button("Load");
        ProgressIndicator loader = UiUtils.createLoader();
        loader.setVisible(false);

        load.setOnAction(e -> {
            AccountDto selected = accountCombo.getValue();
            if (selected == null) {
                UiUtils.showError("Select an account first.");
                return;
            }
            load.setDisable(true);
            loader.setVisible(true);
            Task<List<TransactionDto>> task = new Task<>() {
                @Override
                protected List<TransactionDto> call() {
                    return apiClient.transactions(selected.getId(), 20);
                }
            };
            task.setOnSucceeded(ev -> {
                render(listView, task.getValue());
                load.setDisable(false);
                loader.setVisible(false);
            });
            task.setOnFailed(ev -> {
                load.setDisable(false);
                loader.setVisible(false);
                Throwable ex = task.getException();
                if (ex instanceof ApiException apiEx) {
                    UiUtils.showError(apiEx.getMessage());
                } else {
                    UiUtils.showError("Could not load transactions.");
                }
            });
            new Thread(task).start();
        });

        HBox controls = new HBox(10, load, loader);
        controls.setAlignment(Pos.CENTER_LEFT);

        box.getChildren().addAll(new HBox(10, back, title), new Label("Account"), accountCombo, controls, listView);
        return box;
    }

    private void render(ListView<String> listView, List<TransactionDto> transactions) {
        listView.getItems().setAll(transactions.stream()
                .map(t -> String.format("%s %s %s -> %s (%s)", t.getType(), t.getAmount().setScale(2), t.getFromAccountId(), t.getToAccountId(), t.getStatus()))
                .collect(Collectors.toList()));
    }

    private static class AccountCell extends ListCell<AccountDto> {
        @Override
        protected void updateItem(AccountDto item, boolean empty) {
            super.updateItem(item, empty);
            setText(empty || item == null ? "" : item.getType() + " #" + item.getId());
        }
    }
}
