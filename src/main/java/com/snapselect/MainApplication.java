package com.snapselect;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.text.Font;
import javafx.geometry.Rectangle2D;
import javafx.stage.Screen;
import javafx.scene.image.Image;
import javafx.stage.Stage;

public class MainApplication extends Application {

    private static final String[] FONT_FILES = {
            "/fonts/Inter-Regular.ttf",
            "/fonts/Inter-Bold.ttf",
            "/fonts/Sora-Bold.ttf"
    };

    /** Loads bundled fonts; falls back to the system font if one is missing. */
    private void loadFonts() {
        for (String path : FONT_FILES) {
            try (var stream = getClass().getResourceAsStream(path)) {
                Font font = (stream == null) ? null : Font.loadFont(stream, 14);
                if (font == null) {
                    System.err.println("WARNING: could not load font " + path
                            + " - falling back to the system font.");
                } else {
                    System.out.println("Loaded font " + path + " -> family \""
                            + font.getFamily() + "\", style \"" + font.getStyle() + "\"");
                }
            } catch (Exception e) {
                System.err.println("WARNING: failed to load font " + path + ": " + e.getMessage());
            }
        }
    }

    @Override
    public void start(Stage stage) throws Exception {

        loadFonts();

        Parent root = FXMLLoader.load(
                getClass().getResource("/fxml/dashboard.fxml")
        );

        // Preferred size 1200 x 900, but never more than 90% of the usable screen.
        Rectangle2D screen = Screen.getPrimary().getVisualBounds();
        double width = Math.max(900, Math.min(1200, screen.getWidth() * 0.9));
        double height = Math.max(650, Math.min(900, screen.getHeight() * 0.9));

        Scene scene = new Scene(root, width, height);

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
        stage.centerOnScreen();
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
