package cl.duoc.eftgimnasiovitale;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class HelloApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("vitale-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 920, 750);
        stage.setTitle("VITALE - Centro de Entrenamiento");
        stage.setScene(scene);
        stage.show();
    }
}
