package cl.duoc.torneofutbolito;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class App extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(App.class.getResource("/cl/duoc/torneofutbolito/view/main-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 1100, 680);
        scene.getStylesheets().add(App.class.getResource("/cl/duoc/torneofutbolito/css/estilos.css").toExternalForm());
        stage.setTitle("Torneo Futbolito - Barrio Cup 6v6");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}
