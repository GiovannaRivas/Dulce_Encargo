package cl.duoc.dulceencargo.controller;

import cl.duoc.dulceencargo.dao.PersistenciaException;
import cl.duoc.dulceencargo.model.PedidoPasteleria;
import cl.duoc.dulceencargo.repository.ClienteRepository;
import cl.duoc.dulceencargo.repository.PedidoRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Optional;

public class PrincipalController {

    @FXML
    private TextField txtBuscar;
    @FXML
    private ComboBox<String> cmbFiltroTipo;
    @FXML
    private TableView<PedidoPasteleria> tblPedidos;
    @FXML
    private TableColumn<PedidoPasteleria, String> colCodigo;
    @FXML
    private TableColumn<PedidoPasteleria, String> colTipo;
    @FXML
    private TableColumn<PedidoPasteleria, String> colCliente;
    @FXML
    private TableColumn<PedidoPasteleria, String> colEstado;
    @FXML
    private TableColumn<PedidoPasteleria, String> colTotal;
    @FXML
    private Label lblEtiqueta;
    @FXML
    private Label lblEstado;
    @FXML
    private Button btnRegistrar;
    @FXML
    private Button btnEditar;
    @FXML
    private Button btnEliminar;

    private final ObservableList<PedidoPasteleria> listaPedidos = FXCollections.observableArrayList();
    private PedidoRepository pedidoRepository;
    private ClienteRepository clienteRepository;

    @FXML
    public void initialize() {
        colCodigo.setCellValueFactory(new PropertyValueFactory<>("codigo"));
        colTipo.setCellValueFactory(new PropertyValueFactory<>("tipo"));
        colCliente.setCellValueFactory(new PropertyValueFactory<>("nombreCliente"));
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));
        colTotal.setCellValueFactory(celda ->
                new SimpleStringProperty(formatearPrecio(celda.getValue().calcularTotalPedido())));

        tblPedidos.setItems(listaPedidos);

        cmbFiltroTipo.getItems().addAll("Todos", "Torta", "Cupcakes", "Galletas");
        cmbFiltroTipo.setValue("Todos");

        txtBuscar.textProperty().addListener((observable, textoAnterior, textoNuevo) -> filtrar());

        tblPedidos.getSelectionModel().selectedItemProperty().addListener(
                (observable, anterior, seleccionado) -> mostrarEtiqueta(seleccionado));
    }

    public void inicializar(PedidoRepository pedidoRepository, ClienteRepository clienteRepository) {
        this.pedidoRepository = pedidoRepository;
        this.clienteRepository = clienteRepository;
        try {
            pedidoRepository.cargar();
            clienteRepository.cargar();
            filtrar();
            lblEstado.setText("Pedidos cargados: " + pedidoRepository.listarTodos().size());
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al cargar", e.getMessage());
        }
    }

    @FXML
    private void filtrar() {
        if (pedidoRepository == null) {
            return;
        }
        listaPedidos.setAll(pedidoRepository.buscar(txtBuscar.getText(), cmbFiltroTipo.getValue()));
    }

    @FXML
    private void registrarPedido() {
        abrirFormulario(null);
    }

    @FXML
    private void editarPedido() {
        PedidoPasteleria seleccionado = tblPedidos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.INFORMATION, "Editar pedido", "Selecciona un pedido de la tabla para editarlo.");
            return;
        }
        abrirFormulario(seleccionado);
    }

    @FXML
    private void eliminarPedido() {
        PedidoPasteleria seleccionado = tblPedidos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.INFORMATION, "Eliminar pedido", "Selecciona un pedido de la tabla para eliminarlo.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("¿Eliminar el pedido " + seleccionado.getCodigo() + "?");
        confirmacion.setContentText("Esta acción no se puede deshacer.");

        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isPresent() && respuesta.get() == ButtonType.OK) {
            try {
                pedidoRepository.eliminar(seleccionado.getCodigo());
                filtrar();
                lblEstado.setText("Pedido " + seleccionado.getCodigo() + " eliminado.");
            } catch (IllegalArgumentException e) {
                mostrarAlerta(Alert.AlertType.ERROR, "No se pudo eliminar", e.getMessage());
            } catch (PersistenciaException e) {
                mostrarAlerta(Alert.AlertType.ERROR, "No se pudo eliminar", e.getMessage());
            }
        }
    }

    private void abrirFormulario(PedidoPasteleria pedido) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/duoc/dulceencargo/view/formulario-view.fxml"));
            Parent root = loader.load();

            FormularioController controller = loader.getController();
            controller.inicializar(pedidoRepository, clienteRepository, pedido);

            Stage ventana = new Stage();
            if (pedido == null) {
                ventana.setTitle("Registrar pedido");
            } else {
                ventana.setTitle("Editar pedido " + pedido.getCodigo());
            }
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.setScene(new Scene(root));
            ventana.showAndWait();

            if (controller.isGuardado()) {
                filtrar();
                lblEstado.setText(controller.getMensaje());
                lblEtiqueta.setText("Selecciona un pedido para ver su etiqueta de cocina.");
            }
        } catch (IOException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", "No se pudo abrir el formulario: " + e.getMessage());
        }
    }

    private void mostrarEtiqueta(PedidoPasteleria pedido) {
        if (pedido == null) {
            lblEtiqueta.setText("Selecciona un pedido para ver su etiqueta de cocina.");
            return;
        }
        lblEtiqueta.setText(pedido.generarEtiquetaCocina()
                + "  |  Tiempo estimado: " + pedido.calcularTiempoEstimado() + " h");
    }

    private String formatearPrecio(double precio) {
        return "$" + (int) precio;
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}
