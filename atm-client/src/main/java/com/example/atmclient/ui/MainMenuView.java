package com.example.atmclient.ui;

import com.example.atmclient.AppState;
import com.example.atmclient.ViewRouter;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

public class MainMenuView {
    private final AppState appState;
    private final ViewRouter router;

    public MainMenuView(AppState appState, ViewRouter router) {
        this.appState = appState;
        this.router = router;
    }

    public Parent getView() {
        VBox box = new VBox(12);
        box.setPadding(new Insets(30));
        box.setAlignment(Pos.TOP_CENTER);

        Label welcome = new Label("Welcome, " + (appState.getUser() != null ? appState.getUser().getFullName() : ""));
        welcome.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");

        Button balance = new Button("Balance");
        balance.setMaxWidth(Double.MAX_VALUE);
        balance.setOnAction(e -> router.showBalance());

        Button withdraw = new Button("Withdraw");
        withdraw.setMaxWidth(Double.MAX_VALUE);
        withdraw.setOnAction(e -> router.showWithdraw());

        Button deposit = new Button("Deposit");
        deposit.setMaxWidth(Double.MAX_VALUE);
        deposit.setOnAction(e -> router.showDeposit());

        Button transfer = new Button("Transfer");
        transfer.setMaxWidth(Double.MAX_VALUE);
        transfer.setOnAction(e -> router.showTransfer());

        Button logout = new Button("Logout");
        logout.setMaxWidth(Double.MAX_VALUE);
        logout.setOnAction(e -> router.logout());

        box.getChildren().addAll(welcome, balance, withdraw, deposit, transfer, logout);
        return box;
    }
}
