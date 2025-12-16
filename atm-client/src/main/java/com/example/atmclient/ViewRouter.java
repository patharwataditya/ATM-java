package com.example.atmclient;

import com.example.atmclient.net.ApiClient;
import com.example.atmclient.ui.BalanceView;
import com.example.atmclient.ui.DepositView;
import com.example.atmclient.ui.LoginView;
import com.example.atmclient.ui.MainMenuView;
import com.example.atmclient.ui.TransferView;
import com.example.atmclient.ui.UiUtils;
import com.example.atmclient.ui.WithdrawView;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.input.InputEvent;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

public class ViewRouter {
    private final Stage stage;
    private final ApiClient apiClient;
    private final AppState appState;
    private final BorderPane root;
    private Timeline inactivityTimeline;

    public ViewRouter(Stage stage, ApiClient apiClient, AppState appState) {
        this.stage = stage;
        this.apiClient = apiClient;
        this.appState = appState;
        this.root = new BorderPane();
        Scene scene = new Scene(root, 900, 600);
        stage.setScene(scene);
        stage.setTitle("ATM Client");
        stage.show();
        hookActivity(scene);
        startInactivityWatcher();
    }

    public void showLogin() {
        stage.setTitle("ATM - Login");
        root.setCenter(new LoginView(apiClient, appState, this).getView());
    }

    public void showMenu() {
        stage.setTitle("ATM - Main Menu");
        root.setCenter(new MainMenuView(appState, this).getView());
    }

    public void showBalance() {
        stage.setTitle("ATM - Balances");
        root.setCenter(new BalanceView(apiClient, appState, this).getView());
    }

    public void showWithdraw() {
        stage.setTitle("ATM - Withdraw");
        root.setCenter(new WithdrawView(apiClient, appState, this).getView());
    }

    public void showDeposit() {
        stage.setTitle("ATM - Deposit");
        root.setCenter(new DepositView(apiClient, appState, this).getView());
    }

    public void showTransfer() {
        stage.setTitle("ATM - Transfer");
        root.setCenter(new TransferView(apiClient, appState, this).getView());
    }

    public void logoutDueToInactivity() {
        Platform.runLater(() -> {
            appState.clear();
            apiClient.setToken(null);
            UiUtils.showInfo("Session timeout", "You have been logged out due to inactivity.");
            showLogin();
        });
    }

    public void logout() {
        appState.clear();
        apiClient.setToken(null);
        showLogin();
    }

    private void hookActivity(Scene scene) {
        scene.addEventFilter(InputEvent.ANY, event -> appState.touch());
    }

    private void startInactivityWatcher() {
        inactivityTimeline = new Timeline(new KeyFrame(Duration.seconds(5), event -> {
            if (appState.getToken() == null) {
                return;
            }
            Instant last = appState.getLastActivity();
            if (last == null) {
                return;
            }
            long idleSeconds = ChronoUnit.SECONDS.between(last, Instant.now());
            if (idleSeconds >= 120) {
                logoutDueToInactivity();
            }
        }));
        inactivityTimeline.setCycleCount(Animation.INDEFINITE);
        inactivityTimeline.play();
    }
}
