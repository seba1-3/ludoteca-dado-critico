package cl.duoc.ludoteca;

import cl.duoc.ludoteca.controlador.PrincipalController;
import cl.duoc.ludoteca.dao.ArriendoDAOMySQL;
import cl.duoc.ludoteca.dao.SocioDAOMySQL;
import cl.duoc.ludoteca.repositorio.ArriendoRepository;
import java.io.IOException;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainApp extends Application {

    @Override
    public void start(Stage escenario) throws IOException {
        // Aquí se arma el DAO concreto y se inyecta al Repository.
        ArriendoRepository repositorio = new ArriendoRepository(new ArriendoDAOMySQL(), new SocioDAOMySQL());

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/vista/principal.fxml"));
        loader.setControllerFactory(tipo -> new PrincipalController(repositorio));
        Scene escena = new Scene(loader.load(), 1000, 620);
        escena.getStylesheets().add(getClass().getResource("/estilos/estilos.css").toExternalForm());

        escenario.setTitle("Ludoteca Dado Crítico");
        escenario.setScene(escena);
        escenario.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
