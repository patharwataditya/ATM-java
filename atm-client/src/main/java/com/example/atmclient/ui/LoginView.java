package com.example.atmclient.ui;

import com.example.atmclient.AppState;
import com.example.atmclient.ViewRouter;
import com.example.atmclient.model.LoginResponse;
import com.example.atmclient.net.ApiClient;
import com.example.atmclient.net.ApiException;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class LoginView {
    private final ApiClient apiClient;
    private final AppState appState;
    private final ViewRouter router;

    public LoginView(ApiClient apiClient, AppState appState, ViewRouter router) {
        this.apiClient = apiClient;
        this.appState = appState;
        this.router = router;
    }

    public Parent getView() {
        VBox box = new VBox(12);
        box.setPadding(new Insets(30));
        box.setAlignment(Pos.CENTER);

        Label title = new Label("ATM Login");
        title.setStyle("-fx-font-size: 26px; -fx-font-weight: bold;");

        TextField cardNumberField = new TextField();
        cardNumberField.setPromptText("Card Number");
        PasswordField pinField = new PasswordField();
        pinField.setPromptText("PIN");
        Label errorLabel = new Label();
        errorLabel.setStyle("-fx-text-fill: red;");

        Button loginButton = new Button("Login");
        ProgressIndicator loader = UiUtils.createLoader();
        loader.setVisible(false);

        loginButton.setOnAction(event -> {
            errorLabel.setText("");
            String card = cardNumberField.getText().trim();
            String pin = pinField.getText().trim();
            if (card.isBlank() || pin.isBlank()) {
                errorLabel.setText("Card number and PIN are required.");
                return;
            }
            loginButton.setDisable(true);
            loader.setVisible(true);
            Task<LoginResponse> task = new Task<>() {
                @Override
                protected LoginResponse call() {
                    return apiClient.login(card, pin);
                }
            };
            task.setOnSucceeded(e -> {
                LoginResponse response = task.getValue();
                apiClient.setToken(response.getAccessToken());
                appState.setSession(response.getAccessToken(), response.getUser(), response.getAccounts());
                router.showMenu();
            });
            task.setOnFailed(e -> {
                Throwable ex = task.getException();
                if (ex instanceof ApiException apiEx) {
                    errorLabel.setText(apiEx.getMessage());
                } else {
                    errorLabel.setText("Login failed.");
                }
                loginButton.setDisable(false);
                loader.setVisible(false);
            });
            new Thread(task).start();
        });

        HBox actions = new HBox(10, loginButton, loader);
        actions.setAlignment(Pos.CENTER);

        box.getChildren().addAll(title, cardNumberField, pinField, actions, errorLabel);
        return box;
    }
}
