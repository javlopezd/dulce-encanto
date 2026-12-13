
package cl.dulceencanto.controller;

import cl.dulceencanto.dao.ClienteDAOImpl;
import cl.dulceencanto.model.Cliente;
import cl.dulceencanto.repository.ClienteRepository;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

public class MainController {

    @FXML
    private TextField txtNombre;

    @FXML
    private TextField txtTelefono;

    @FXML
    private TextField txtCorreo;

    @FXML
    private TableView<Cliente> tablaClientes;

    @FXML
    private TableColumn<Cliente, Integer> colId;

    @FXML
    private TableColumn<Cliente, String> colNombre;

    @FXML
    private TableColumn<Cliente, String> colTelefono;

    @FXML
    private TableColumn<Cliente, String> colCorreo;

    @FXML
    private Label lblEstado;

    private ClienteRepository clienteRepository;

    private ObservableList<Cliente> listaClientes;

    @FXML
    private void initialize() {

        clienteRepository = new ClienteRepository(
                new ClienteDAOImpl()
        );

        listaClientes = FXCollections.observableArrayList();

        colId.setCellValueFactory(
                new PropertyValueFactory<>("id")
        );

        colNombre.setCellValueFactory(
                new PropertyValueFactory<>("nombre")
        );

        colTelefono.setCellValueFactory(
                new PropertyValueFactory<>("telefono")
        );

        colCorreo.setCellValueFactory(
                new PropertyValueFactory<>("correo")
        );

        tablaClientes.setItems(listaClientes);

        tablaClientes.getSelectionModel()
                .selectedItemProperty()
                .addListener((observable, anterior, seleccionado) -> {

                    if (seleccionado != null) {
                        txtNombre.setText(seleccionado.getNombre());
                        txtTelefono.setText(seleccionado.getTelefono());
                        txtCorreo.setText(seleccionado.getCorreo());
                    }
                });

        cargarClientes();
    }

    private void cargarClientes() {

        try {
            listaClientes.setAll(
                    clienteRepository.obtenerTodos()
            );

            lblEstado.setText("Clientes cargados correctamente.");

        } catch (Exception e) {
            mostrarAlerta(
                    Alert.AlertType.ERROR,
                    "Error",
                    "No se pudieron cargar los clientes."
            );
        }
    }

    @FXML
    private void registrarCliente() {

        try {
            Cliente cliente = new Cliente(
                    txtNombre.getText(),
                    txtTelefono.getText(),
                    txtCorreo.getText()
            );

            clienteRepository.insertar(cliente);

            cargarClientes();
            limpiarFormulario();

            mostrarAlerta(
                    Alert.AlertType.INFORMATION,
                    "Registro exitoso",
                    "El cliente fue registrado correctamente."
            );

        } catch (Exception e) {
            mostrarAlerta(
                    Alert.AlertType.ERROR,
                    "Error al registrar",
                    e.getMessage()
            );
        }
    }

    @FXML
    private void modificarCliente() {

        Cliente seleccionado = tablaClientes
                .getSelectionModel()
                .getSelectedItem();

        if (seleccionado == null) {
            mostrarAlerta(
                    Alert.AlertType.WARNING,
                    "Atención",
                    "Selecciona un cliente de la tabla."
            );
            return;
        }

        try {
            Cliente cliente = new Cliente(
                    txtNombre.getText(),
                    txtTelefono.getText(),
                    txtCorreo.getText()
            );

            cliente.setId(seleccionado.getId());

            clienteRepository.actualizar(cliente);

            cargarClientes();
            limpiarFormulario();

            mostrarAlerta(
                    Alert.AlertType.INFORMATION,
                    "Actualización exitosa",
                    "El cliente fue modificado correctamente."
            );

        } catch (Exception e) {
            mostrarAlerta(
                    Alert.AlertType.ERROR,
                    "Error al modificar",
                    e.getMessage()
            );
        }
    }

    @FXML
    private void eliminarCliente() {

        Cliente seleccionado = tablaClientes
                .getSelectionModel()
                .getSelectedItem();

        if (seleccionado == null) {
            mostrarAlerta(
                    Alert.AlertType.WARNING,
                    "Atención",
                    "Selecciona un cliente de la tabla."
            );
            return;
        }

        Alert confirmacion = new Alert(
                Alert.AlertType.CONFIRMATION
        );

        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("Eliminar cliente");
        confirmacion.setContentText(
                "¿Deseas eliminar a " + seleccionado.getNombre() + "?"
        );

        if (confirmacion.showAndWait().orElse(ButtonType.CANCEL)
                == ButtonType.OK) {

            try {
                clienteRepository.eliminar(seleccionado.getId());

                cargarClientes();
                limpiarFormulario();

                mostrarAlerta(
                        Alert.AlertType.INFORMATION,
                        "Eliminación exitosa",
                        "El cliente fue eliminado correctamente."
                );

            } catch (Exception e) {
                mostrarAlerta(
                        Alert.AlertType.ERROR,
                        "Error al eliminar",
                        e.getMessage()
                );
            }
        }
    }

    @FXML
    private void limpiarFormulario() {

        txtNombre.clear();
        txtTelefono.clear();
        txtCorreo.clear();

        tablaClientes.getSelectionModel().clearSelection();

        lblEstado.setText("Formulario limpio.");
    }

    private void mostrarAlerta(
            Alert.AlertType tipo,
            String titulo,
            String mensaje
    ) {

        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}
