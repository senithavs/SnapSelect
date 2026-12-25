package com.snapselect;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.image.Image;
import javafx.stage.Stage;

public class MainApplication extends Application {

    @Override
    public void start(Stage stage) throws Exception {

        Parent root = FXMLLoader.load(
                getClass().getResource("/fxml/dashboard.fxml")
        );

        Scene scene = new Scene(root, 1100, 720);

        stage.getIcons().add(new Image(
                getClass().getResourceAsStream("/images/SnapSelectLogo.png")
        ));
        stage.setTitle("SnapSelect - Smart Photo Selection");
        stage.getIcons().add(new Image(
                getClass().getResourceAsStream("/images/app-icon.png")
        ));
        setDockIcon();
        stage.setMinWidth(900);
        stage.setMinHeight(650);
        stage.setScene(scene);
        stage.show();
    }

    /** Sets the macOS Dock icon (the window icon alone does not cover it). */
    private void setDockIcon() {
        try {
            if (java.awt.Taskbar.isTaskbarSupported()) {
                java.awt.Taskbar taskbar = java.awt.Taskbar.getTaskbar();
                if (taskbar.isSupported(java.awt.Taskbar.Feature.ICON_IMAGE)) {
                    taskbar.setIconImage(javax.imageio.ImageIO.read(
                            getClass().getResourceAsStream("/images/app-icon.png")
                    ));
                }
            }
        } catch (Exception e) {
            System.err.println("Could not set dock icon: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
