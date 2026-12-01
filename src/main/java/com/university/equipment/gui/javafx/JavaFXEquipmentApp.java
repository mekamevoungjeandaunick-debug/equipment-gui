package com.university.equipment.gui.javafx;

import java.io.IOException;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class JavaFXEquipmentApp extends Application {

    @Override
    public void start(Stage stage) throws IOException {

        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("equipment-view.fxml")
        );

        Parent root = loader.load();

        Scene scene = new Scene(root, 900, 600);

        scene.getStylesheets().add(
                getClass().getResource("equipment.css").toExternalForm()
        );

        stage.setTitle("Equipment Management System - JavaFX");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
