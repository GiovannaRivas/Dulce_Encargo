package cl.duoc.dulceencargo.controller;

import cl.duoc.dulceencargo.dao.PersistenciaException;
import cl.duoc.dulceencargo.model.Cliente;
import cl.duoc.dulceencargo.model.Cupcakes;
import cl.duoc.dulceencargo.model.Galletas;
import cl.duoc.dulceencargo.model.PedidoPasteleria;
import cl.duoc.dulceencargo.model.Torta;
import cl.duoc.dulceencargo.repository.ClienteRepository;
import cl.duoc.dulceencargo.repository.PedidoRepository;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.TitledPane;
import javafx.stage.Stage;

public class FormularioController {

    @FXML
    private Label lblTitulo;
    @FXML
    private TextField txtCodigo;
    @FXML
    private ComboBox<String> cmbTipo;
    @FXML
    private ComboBox<String> cmbEstado;
    @FXML
    private ComboBox<String> cmbEntrega;
    @FXML
    private TextField txtSabor;
    @FXML
    private ComboBox<Cliente> cmbCliente;
    @FXML
    private CheckBox chkClienteNuevo;
    @FXML
    private TextField txtRut;
    @FXML
    private TextField txtNombre;
    @FXML
    private TextField txtTelefono;
    @FXML
    private TextField txtDireccion;
    @FXML
    private TitledPane tpTorta;
    @FXML
    private TextField txtPorciones;
    @FXML
    private CheckBox chkTematica;
    @FXML
    private TitledPane tpCupcakes;
    @FXML
    private TextField txtCajas;
    @FXML
    private ComboBox<String> cmbRelleno;
    @FXML
    private TitledPane tpGalletas;
    @FXML
    private TextField txtDocenas;
    @FXML
    private ComboBox<String> cmbTipoGalleta;
    @FXML
    private Button btnGuardar;

    private PedidoRepository pedidoRepository;
    private ClienteRepository clienteRepository;
    private PedidoPasteleria pedidoEditar;
    private boolean guardado = false;
    private String mensaje = "";

    @FXML
    public void initialize() {
        cmbTipo.getItems().addAll("Torta", "Cupcakes", "Galletas");
        cmbEntrega.getItems().addAll(PedidoPasteleria.ENTREGAS);
        cmbRelleno.getItems().addAll(Cupcakes.RELLENOS);
        cmbTipoGalleta.getItems().addAll(Galletas.TIPOS_GALLETA);
        cambiarTipo();
        cambiarModoCliente();
    }

    public void inicializar(PedidoRepository pedidoRepository, ClienteRepository clienteRepository,
                            PedidoPasteleria pedidoEditar) {
        this.pedidoRepository = pedidoRepository;
        this.clienteRepository = clienteRepository;
        this.pedidoEditar = pedidoEditar;
        cargarClientes();

        if (pedidoEditar == null) {
            lblTitulo.setText("Nuevo pedido");
            cmbEstado.getItems().add(PedidoPasteleria.ESTADOS[0]);
            cmbEstado.setValue(PedidoPasteleria.ESTADOS[0]);
            cmbEstado.setDisable(true);
        } else {
            lblTitulo.setText("Editar pedido " + pedidoEditar.getCodigo());
            cargarDatos(pedidoEditar);
        }
    }

    private void cargarClientes() {
        cmbCliente.getItems().setAll(clienteRepository.listarTodos());
    }

    private void cargarDatos(PedidoPasteleria pedido) {
        txtCodigo.setText(pedido.getCodigo());
        txtCodigo.setDisable(true);

        int posicionActual = PedidoPasteleria.posicionEstado(pedido.getEstado());
        for (int i = posicionActual; i < PedidoPasteleria.ESTADOS.length; i++) {
            cmbEstado.getItems().add(PedidoPasteleria.ESTADOS[i]);
        }
        cmbEstado.setValue(pedido.getEstado());

        cmbEntrega.setValue(pedido.getEntrega());
        txtSabor.setText(pedido.getSabor());
        cmbCliente.setValue(clienteRepository.buscarPorRut(pedido.getCliente().getRut()));

        if (pedido instanceof Torta) {
            Torta torta = (Torta) pedido;
            cmbTipo.setValue("Torta");
            txtPorciones.setText(String.valueOf(torta.getPorciones()));
            chkTematica.setSelected(torta.isDecoracionTematica());
        } else if (pedido instanceof Cupcakes) {
            Cupcakes cupcakes = (Cupcakes) pedido;
            cmbTipo.setValue("Cupcakes");
            txtCajas.setText(String.valueOf(cupcakes.getCajas()));
            cmbRelleno.setValue(cupcakes.getRelleno());
        } else if (pedido instanceof Galletas) {
            Galletas galletas = (Galletas) pedido;
            cmbTipo.setValue("Galletas");
            txtDocenas.setText(String.valueOf(galletas.getDocenas()));
            cmbTipoGalleta.setValue(galletas.getTipoGalleta());
        }
        cambiarTipo();
    }

    @FXML
    private void cambiarTipo() {
        String tipo = cmbTipo.getValue();
        boolean esTorta = "Torta".equals(tipo);
        boolean sonCupcakes = "Cupcakes".equals(tipo);
        boolean sonGalletas = "Galletas".equals(tipo);

        tpTorta.setDisable(!esTorta);
        tpCupcakes.setDisable(!sonCupcakes);
        tpGalletas.setDisable(!sonGalletas);
    }

    @FXML
    private void cambiarModoCliente() {
        boolean nuevo = chkClienteNuevo.isSelected();
        cmbCliente.setDisable(nuevo);
        txtRut.setDisable(!nuevo);
        txtNombre.setDisable(!nuevo);
        txtTelefono.setDisable(!nuevo);
        txtDireccion.setDisable(!nuevo);
    }

    @FXML
    private void guardarPedido() {
        try {
            Cliente cliente = obtenerCliente();
            PedidoPasteleria pedido = crearPedido(cliente);

            if (chkClienteNuevo.isSelected()) {
                clienteRepository.registrar(cliente);
                chkClienteNuevo.setSelected(false);
                cargarClientes();
                cmbCliente.setValue(cliente);
                cambiarModoCliente();
            }

            if (pedidoEditar == null) {
                pedidoRepository.registrar(pedido);
                mensaje = "Pedido " + pedido.getCodigo() + " registrado.";
            } else {
                pedidoRepository.actualizar(pedido);
                mensaje = "Pedido " + pedido.getCodigo() + " actualizado.";
            }
            guardado = true;
            cerrarVentana();

        } catch (IllegalArgumentException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Revisa los datos", e.getMessage());
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de base de datos", e.getMessage());
        }
    }

    private Cliente obtenerCliente() {
        if (chkClienteNuevo.isSelected()) {
            return new Cliente(
                    txtRut.getText().trim().toUpperCase(),
                    txtNombre.getText(),
                    txtTelefono.getText().trim(),
                    txtDireccion.getText());
        }
        Cliente cliente = cmbCliente.getValue();
        if (cliente == null) {
            throw new IllegalArgumentException("Selecciona un cliente o marca \"Registrar cliente nuevo\".");
        }
        return cliente;
    }

    private PedidoPasteleria crearPedido(Cliente cliente) {
        String tipo = cmbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Selecciona el tipo de pedido: Torta, Cupcakes o Galletas.");
        }

        String codigo = txtCodigo.getText().trim().toUpperCase();
        String estado = cmbEstado.getValue();
        String entrega = cmbEntrega.getValue();
        String sabor = txtSabor.getText();

        if (tipo.equals("Torta")) {
            int porciones = leerEntero(txtPorciones, "Porciones");
            boolean tematica = chkTematica.isSelected();
            if (pedidoEditar == null) {
                return new Torta(codigo, entrega, sabor, cliente, porciones, tematica);
            }
            return new Torta(codigo, estado, entrega, sabor, cliente, porciones, tematica);
        } else if (tipo.equals("Cupcakes")) {
            int cajas = leerEntero(txtCajas, "Cajas");
            String relleno = cmbRelleno.getValue();
            if (pedidoEditar == null) {
                return new Cupcakes(codigo, entrega, sabor, cliente, cajas, relleno);
            }
            return new Cupcakes(codigo, estado, entrega, sabor, cliente, cajas, relleno);
        } else {
            int docenas = leerEntero(txtDocenas, "Docenas");
            String tipoGalleta = cmbTipoGalleta.getValue();
            if (pedidoEditar == null) {
                return new Galletas(codigo, entrega, sabor, cliente, docenas, tipoGalleta);
            }
            return new Galletas(codigo, estado, entrega, sabor, cliente, docenas, tipoGalleta);
        }
    }

    private int leerEntero(TextField campo, String nombreCampo) {
        try {
            return Integer.parseInt(campo.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("El campo " + nombreCampo + " debe ser un número entero.");
        }
    }

    @FXML
    private void cancelar() {
        cerrarVentana();
    }

    private void cerrarVentana() {
        Stage ventana = (Stage) btnGuardar.getScene().getWindow();
        ventana.close();
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }

    public boolean isGuardado() {
        return guardado;
    }

    public String getMensaje() {
        return mensaje;
    }
}
