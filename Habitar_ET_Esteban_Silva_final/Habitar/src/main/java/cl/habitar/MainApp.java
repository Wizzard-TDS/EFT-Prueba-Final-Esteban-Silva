package cl.habitar;

import cl.habitar.controlador.PrincipalController;
import cl.habitar.datos.PropiedadDAOMySQL;
import cl.habitar.datos.PropietarioDAOMySQL;
import cl.habitar.repositorio.PropiedadRepository;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class MainApp extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/habitar/principal.fxml"));
        Parent vista = loader.load();
        PropiedadRepository repositorio =
                new PropiedadRepository(new PropiedadDAOMySQL(), new PropietarioDAOMySQL());
        PrincipalController controlador = loader.getController();
        controlador.setRepositorio(repositorio);

        stage.setTitle("Corredora Habitar");
        stage.setScene(new Scene(vista));
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
