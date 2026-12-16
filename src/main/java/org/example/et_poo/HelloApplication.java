package org.example.et_poo;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.example.et_poo.DaoImpl.OrdenTrabajoDaoImpl;

import java.io.IOException;

public class HelloApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        new OrdenTrabajoDaoImpl().sincronizarContadores();
        FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("View/MainView.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 320, 240);
        stage.setTitle("Hello!");
        stage.setScene(scene);
        stage.show();
    }
}
