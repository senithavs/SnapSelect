package com.snapselect;

public class MainApp {

package com.snapselect;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

    public class MainApp extends Application {

        @Override
        public void start(Stage stage) {

            Label welcome = new Label("Welcome to SnapSelect!");

            StackPane root = new StackPane(welcome);

            Scene scene = new Scene(root, 1000, 650);

            stage.setTitle("SnapSelect - Smart Photo Selection");
            stage.setScene(scene);
            stage.show();
        }

        public static void main(String[] args) {
            launch(args);
        }
    }

}
