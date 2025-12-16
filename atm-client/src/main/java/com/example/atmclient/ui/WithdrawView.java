package com.example.atmclient.ui;

import com.example.atmclient.AppState;
import com.example.atmclient.model.AccountDto;
import com.example.atmclient.net.ApiClient;
import com.example.atmclient.net.ApiException;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.math.BigDecimal;

public class WithdrawView {
    private final ApiClient apiClient;
    private final AppState appState;
    private final com.example.atmclient.ViewRouter router;

    public WithdrawView(ApiClient apiClient, AppState appState, com.example.atmclient.ViewRouter router) {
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

        Label title = new Label("Withdraw");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        ComboBox<AccountDto> accountCombo = new ComboBox<>();
        accountCombo.getItems().setAll(appState.getAccounts());
        accountCombo.setCellFactory(list -> new ListCell<>() {
            @Override
            protected void updateItem(AccountDto item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : item.getType() + " #" + item.getId());
            }
        });
        accountCombo.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(AccountDto item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : item.getType() + " #" + item.getId());
            }
        });

        TextField amountField = new TextField();
        amountField.setPromptText("Amount");
        Label error = new Label();
        error.setStyle("-fx-text-fill: red;");

        Button submit = new Button("Withdraw");
        ProgressIndicator loader = UiUtils.createLoader();
        loader.setVisible(false);

        submit.setOnAction(e -> {
            error.setText("");
            AccountDto selected = accountCombo.getValue();
            if (selected == null) {
                error.setText("Select an account");
                return;
            }
            BigDecimal amount;
            try {
                amount = new BigDecimal(amountField.getText()).setScale(2);
            } catch (Exception ex) {
                error.setText("Invalid amount");
                return;
            }
            submit.setDisable(true);
            loader.setVisible(true);
            Task<AccountDto> task = new Task<>() {
                @Override
                protected AccountDto call() {
                    return apiClient.withdraw(selected.getId(), amount);
                }
            };
            task.setOnSucceeded(ev -> {
                AccountDto updated = task.getValue();
                appState.updateAccount(updated);
                UiUtils.showInfo("Success", "Withdrawal completed.");
                submit.setDisable(false);
                loader.setVisible(false);
            });
            task.setOnFailed(ev -> {
                submit.setDisable(false);
                loader.setVisible(false);
                Throwable ex = task.getException();
                if (ex instanceof ApiException apiEx) {
                    error.setText(apiEx.getMessage());
                } else {
                    error.setText("Operation failed");
                }
            });
            new Thread(task).start();
        });

        HBox action = new HBox(10, submit, loader);
        action.setAlignment(Pos.CENTER_LEFT);

        box.getChildren().addAll(new HBox(10, back, title), new Label("Account"), accountCombo, new Label("Amount"), amountField, action, error);
        return box;
    }
}
