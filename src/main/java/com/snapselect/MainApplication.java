package com.snapselect;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import java.util.logging.Level;
import java.util.logging.Logger;

public class MainApplication extends Application {

    private static final Logger LOGGER = Logger.getLogger(MainApplication.class.getName());

    @Override
    public void init() {
        // Catch anything that escapes on any thread, including the JavaFX Application Thread.
        Thread.setDefaultUncaughtExceptionHandler((thread, throwable) -> {
            LOGGER.log(Level.SEVERE, "Uncaught exception in thread " + thread.getName(), throwable);
            showError("Unexpected error", throwable);
        });
    }

    @Override
    public void start(Stage stage) {
        try {
            Label welcome = new Label("Welcome to SnapSelect!");
            StackPane root = new StackPane(welcome);
            Scene scene = new Scene(root, 1000, 650);

            stage.setTitle("SnapSelect - Smart Photo Selection");
            stage.setScene(scene);
            stage.show();
        } catch (RuntimeException e) {
            LOGGER.log(Level.SEVERE, "Failed to start SnapSelect", e);
            showError("SnapSelect could not start", e);
            Platform.exit();
        }
    }

    @Override
    public void stop() {
        LOGGER.info("SnapSelect closed");
    }

    private static void showError(String header, Throwable error) {
        Runnable show = () -> {
            try {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("SnapSelect");
                alert.setHeaderText(header);
                alert.setContentText(error.getMessage() != null ? error.getMessage() : error.toString());
                alert.showAndWait();
            } catch (RuntimeException ignored) {
                // Dialog itself failed; the error has already been logged.
            }
        };
        if (Platform.isFxApplicationThread()) {
            show.run();
        } else {
            Platform.runLater(show);
        }
    }

    public static void main(String[] args) {
        try {
            launch(args);
        } catch (RuntimeException e) {
            LOGGER.log(Level.SEVERE, "JavaFX failed to launch", e);
            System.exit(1);
        }
    }
}
