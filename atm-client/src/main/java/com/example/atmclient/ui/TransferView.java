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

public class TransferView {
    private final ApiClient apiClient;
    private final AppState appState;
    private final com.example.atmclient.ViewRouter router;

    public TransferView(ApiClient apiClient, AppState appState, com.example.atmclient.ViewRouter router) {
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

        Label title = new Label("Transfer");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        ComboBox<AccountDto> fromCombo = new ComboBox<>();
        fromCombo.getItems().setAll(appState.getAccounts());
        fromCombo.setCellFactory(list -> new AccountCell());
        fromCombo.setButtonCell(new AccountCell());

        ComboBox<AccountDto> toCombo = new ComboBox<>();
        toCombo.getItems().setAll(appState.getAccounts());
        toCombo.setCellFactory(list -> new AccountCell());
        toCombo.setButtonCell(new AccountCell());

        TextField amountField = new TextField();
        amountField.setPromptText("Amount");
        Label error = new Label();
        error.setStyle("-fx-text-fill: red;");

        Button submit = new Button("Transfer");
        ProgressIndicator loader = UiUtils.createLoader();
        loader.setVisible(false);

        submit.setOnAction(e -> {
            error.setText("");
            AccountDto from = fromCombo.getValue();
            AccountDto to = toCombo.getValue();
            if (from == null || to == null) {
                error.setText("Select from and to accounts");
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
            Task<Void> task = new Task<>() {
                @Override
                protected Void call() {
                    apiClient.transfer(from.getId(), to.getId(), amount);
                    return null;
                }
            };
            task.setOnSucceeded(ev -> {
                UiUtils.showInfo("Success", "Transfer completed.");
                refreshAccounts();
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

        box.getChildren().addAll(new HBox(10, back, title),
                new Label("From account"), fromCombo,
                new Label("To account"), toCombo,
                new Label("Amount"), amountField,
                action, error);
        return box;
    }

    private static class AccountCell extends ListCell<AccountDto> {
        @Override
        protected void updateItem(AccountDto item, boolean empty) {
            super.updateItem(item, empty);
            setText(empty || item == null ? "" : item.getType() + " #" + item.getId());
        }
    }

    private void refreshAccounts() {
        Task<java.util.List<AccountDto>> task = new Task<>() {
            @Override
            protected java.util.List<AccountDto> call() {
                return apiClient.fetchAccounts();
            }
        };
        task.setOnSucceeded(e -> {
            appState.setSession(appState.getToken(), appState.getUser(), task.getValue());
        });
        task.setOnFailed(e -> UiUtils.showError("Could not refresh accounts after transfer"));
        new Thread(task).start();
    }
}
