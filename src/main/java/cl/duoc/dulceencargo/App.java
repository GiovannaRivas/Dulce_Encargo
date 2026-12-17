package cl.duoc.dulceencargo;

import cl.duoc.dulceencargo.controller.PrincipalController;
import cl.duoc.dulceencargo.dao.ClienteDaoMySQL;
import cl.duoc.dulceencargo.dao.PedidoDaoMySQL;
import cl.duoc.dulceencargo.database.DatabaseConnection;
import cl.duoc.dulceencargo.repository.ClienteRepository;
import cl.duoc.dulceencargo.repository.PedidoRepository;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

public class App extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        if (!DatabaseConnection.probarConexion()) {
            Alert alerta = new Alert(Alert.AlertType.ERROR);
            alerta.setTitle("Sin conexión");
            alerta.setHeaderText("No se pudo conectar a la base de datos");
            alerta.setContentText("Inicia MySQL en XAMPP y ejecuta el script dulce_encargo.sql.");
            alerta.showAndWait();
            return;
        }

        PedidoRepository pedidoRepository = new PedidoRepository(new PedidoDaoMySQL());
        ClienteRepository clienteRepository = new ClienteRepository(new ClienteDaoMySQL());

        URL url = App.class.getResource("/cl/duoc/dulceencargo/view/principal-view.fxml");
        if (url == null) {
            throw new IOException("No se encontró principal-view.fxml");
        }

        FXMLLoader loader = new FXMLLoader(url);
        Scene scene = new Scene(loader.load());

        PrincipalController controller = loader.getController();
        controller.inicializar(pedidoRepository, clienteRepository);

        stage.setTitle("Dulce Encargo - Pastelería");
        stage.setScene(scene);
        stage.show();
    }
}
