
package com.snapselect;

import com.snapselect.Controller.DashboardController;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainApplication extends Application {

    @Override
    public void start(Stage stage) {

        DashboardController dashboardController =
                new DashboardController();

        Scene scene = new Scene(
                dashboardController.createDashboard(),
                1000,
                650
        );
        scene.getStylesheets().add(
                getClass().getResource("/css/dashboard.css").toExternalForm()
        );

        stage.setTitle("SnapSelect - Smart Photo Selection");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
