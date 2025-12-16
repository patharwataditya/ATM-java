package com.example.atmclient.ui;

import javafx.application.Platform;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;

public final class UiUtils {
    private UiUtils() {}

    public static String formatMoney(BigDecimal value, String currency) {
        NumberFormat format = NumberFormat.getCurrencyInstance(Locale.US);
        return format.format(value) + " " + currency;
    }

    public static void showError(String message) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setHeaderText("Error");
            alert.setContentText(message);
            alert.getDialogPane().setMinHeight(Region.USE_PREF_SIZE);
            alert.showAndWait();
        });
    }

    public static void showInfo(String title, String message) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setHeaderText(title);
            alert.setContentText(message);
            alert.getDialogPane().setMinHeight(Region.USE_PREF_SIZE);
            alert.showAndWait();
        });
    }

    public static HBox labeledValue(String label, String value) {
        Label left = new Label(label);
        Label right = new Label(value);
        HBox box = new HBox(10, left, right);
        return box;
    }

    public static ProgressIndicator createLoader() {
        ProgressIndicator indicator = new ProgressIndicator();
        indicator.setPrefSize(30, 30);
        return indicator;
    }
}
