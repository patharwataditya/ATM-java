package com.example.atmclient;

import com.example.atmclient.net.ApiClient;
import javafx.application.Application;
import javafx.stage.Stage;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class AtmClientApplication extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        Properties properties = new Properties();
        try (InputStream in = getClass().getResourceAsStream("/config.properties")) {
            properties.load(in);
        }
        String baseUrl = properties.getProperty("baseUrl", "http://localhost:8080");
        ApiClient apiClient = new ApiClient(baseUrl);
        AppState appState = new AppState();
        ViewRouter router = new ViewRouter(stage, apiClient, appState);
        router.showLogin();
    }

    public static void main(String[] args) {
        launch();
    }
}
