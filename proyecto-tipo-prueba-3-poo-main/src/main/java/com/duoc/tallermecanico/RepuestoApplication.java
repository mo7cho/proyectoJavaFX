package com.duoc.tallermecanico;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class RepuestoApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(RepuestoApplication.class.getResource("repuesto-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 1000, 700);
        stage.setTitle("Taller mecánico - Mantenedor de repuestos");
        stage.setScene(scene);
        stage.show();
    }
}
