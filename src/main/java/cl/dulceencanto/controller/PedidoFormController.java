package cl.dulceencanto.controller;

import cl.dulceencanto.model.Cliente;
import cl.dulceencanto.model.Decoracion;
import cl.dulceencanto.model.EstadoPedido;
import cl.dulceencanto.model.Pedido;
import cl.dulceencanto.model.PedidoCajaDulces;
import cl.dulceencanto.model.PedidoTorta;
import cl.dulceencanto.model.Presentacion;
import cl.dulceencanto.model.Relleno;
import cl.dulceencanto.model.Variedad;
import cl.dulceencanto.service.PedidoService;
import cl.dulceencanto.util.Interfaz;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;
import javafx.util.StringConverter;

import java.time.LocalDate;

public class PedidoFormController {

    @FXML private Label lblTitulo;
    @FXML private TextField txtCodigo;
    @FXML private DatePicker dpRegistro;
    @FXML private DatePicker dpEntrega;
    @FXML private TextField txtEstado;
    @FXML private TextArea txtDescripcion;
    @FXML private ComboBox<String> cmbTipo;
    @FXML private RadioButton rbExistente;
    @FXML private RadioButton rbNuevo;
    @FXML private ComboBox<Cliente> cmbCliente;
    @FXML private GridPane panelClienteNuevo;
    @FXML private TextField txtNombre;
    @FXML private TextField txtTelefono;
    @FXML private TextField txtCorreo;
    @FXML private GridPane panelTorta;
    @FXML private TextField txtPorciones;
    @FXML private TextField txtPisos;
    @FXML private ComboBox<Relleno> cmbRelleno;
    @FXML private ComboBox<Decoracion> cmbDecoracion;
    @FXML private GridPane panelCaja;
    @FXML private TextField txtUnidades;
    @FXML private ComboBox<Variedad> cmbVariedad;
    @FXML private ComboBox<Presentacion> cmbPresentacion;
    @FXML private Button btnGuardar;

    private PedidoService pedidoService;
    private Pedido pedidoOriginal;
    private boolean guardado;

    @FXML
    private void initialize() {
        cmbTipo.setItems(FXCollections.observableArrayList(PedidoTorta.TIPO, PedidoCajaDulces.TIPO));
        cmbRelleno.setItems(FXCollections.observableArrayList(Relleno.values()));
        cmbDecoracion.setItems(FXCollections.observableArrayList(Decoracion.values()));
        cmbVariedad.setItems(FXCollections.observableArrayList(Variedad.values()));
        cmbPresentacion.setItems(FXCollections.observableArrayList(Presentacion.values()));

        cmbCliente.setConverter(new StringConverter<>() {
            @Override
            public String toString(Cliente cliente) {
                return cliente == null ? "" : cliente.getNombre() + " · " + cliente.getCorreo();
            }

            @Override
            public Cliente fromString(String texto) {
                return null;
            }
        });

        cmbCliente.disableProperty().bind(rbExistente.selectedProperty().not());
        panelClienteNuevo.disableProperty().bind(rbNuevo.selectedProperty().not());
        panelTorta.disableProperty().bind(cmbTipo.valueProperty().isNotEqualTo(PedidoTorta.TIPO));
        panelCaja.disableProperty().bind(cmbTipo.valueProperty().isNotEqualTo(PedidoCajaDulces.TIPO));

        cmbTipo.valueProperty().addListener((obs, anterior, nuevo) -> limpiarCamposDeshabilitados());
        rbExistente.selectedProperty().addListener((obs, anterior, seleccionado) -> {
            if (seleccionado) {
                limpiarClienteNuevo();
            }
        });
    }

    public void configurar(PedidoService pedidoService, Pedido pedido) {
        this.pedidoService = pedidoService;
        this.pedidoOriginal = pedido;

        cmbCliente.setItems(FXCollections.observableArrayList(pedidoService.listarClientes()));

        if (pedido == null) {
            configurarNuevo();
        } else {
            configurarEdicion(pedido);
        }
    }

    private void configurarNuevo() {
        LocalDate hoy = LocalDate.now();
        lblTitulo.setText("Nuevo pedido");
        txtCodigo.setText(pedidoService.generarCodigo(hoy));
        dpRegistro.setValue(hoy);
        txtEstado.setText(EstadoPedido.RECIBIDO.getEtiqueta());
        if (cmbCliente.getItems().isEmpty()) {
            rbExistente.setDisable(true);
            rbNuevo.setSelected(true);
        }
    }

    private void configurarEdicion(Pedido pedido) {
        lblTitulo.setText("Editar pedido " + pedido.getCodigo());
        btnGuardar.setText("Guardar cambios");
        txtCodigo.setText(pedido.getCodigo());
        dpRegistro.setValue(pedido.getFechaRegistro());
        dpEntrega.setValue(pedido.getFechaEntrega());
        txtEstado.setText(pedido.getEstado().getEtiqueta());
        txtDescripcion.setText(pedido.getDescripcion());

        cmbTipo.setValue(pedido.getTipo());
        cmbTipo.setDisable(true);

        rbNuevo.setDisable(true);
        cmbCliente.getItems().stream()
                .filter(cliente -> cliente.getId() == pedido.getCliente().getId())
                .findFirst()
                .ifPresent(cmbCliente::setValue);

        if (pedido instanceof PedidoTorta torta) {
            txtPorciones.setText(String.valueOf(torta.getPorciones()));
            txtPisos.setText(String.valueOf(torta.getPisos()));
            cmbRelleno.setValue(torta.getRelleno());
            cmbDecoracion.setValue(torta.getDecoracion());
        } else if (pedido instanceof PedidoCajaDulces caja) {
            txtUnidades.setText(String.valueOf(caja.getUnidades()));
            cmbVariedad.setValue(caja.getVariedad());
            cmbPresentacion.setValue(caja.getPresentacion());
        }
    }

    private void limpiarCamposDeshabilitados() {
        String tipo = cmbTipo.getValue();
        if (!PedidoTorta.TIPO.equals(tipo)) {
            txtPorciones.clear();
            txtPisos.clear();
            cmbRelleno.setValue(null);
            cmbDecoracion.setValue(null);
        }
        if (!PedidoCajaDulces.TIPO.equals(tipo)) {
            txtUnidades.clear();
            cmbVariedad.setValue(null);
            cmbPresentacion.setValue(null);
        }
    }

    private void limpiarClienteNuevo() {
        txtNombre.clear();
        txtTelefono.clear();
        txtCorreo.clear();
    }

    @FXML
    private void guardar() {
        try {
            Cliente cliente = obtenerCliente();
            Pedido pedido = construirPedido(cliente);

            if (pedidoOriginal == null) {
                pedidoService.registrar(pedido);
            } else {
                pedidoService.actualizar(pedido);
            }

            guardado = true;
            cerrar();

        } catch (IllegalArgumentException e) {
            Interfaz.error("Dato inválido", Interfaz.MENSAJE_DATO_INVALIDO, e.getMessage());
        } catch (RuntimeException e) {
            Interfaz.error("Error de base de datos", "No se pudo guardar el pedido.",
                    "Verifique que MySQL esté iniciado en XAMPP e intente nuevamente.");
        }
    }

    private Cliente obtenerCliente() {
        if (rbNuevo.isSelected()) {
            return new Cliente(txtNombre.getText(), txtTelefono.getText(), txtCorreo.getText());
        }
        Cliente seleccionado = cmbCliente.getValue();
        if (seleccionado == null) {
            throw new IllegalArgumentException("Cliente: seleccione un cliente de la lista o elija la opción «Cliente nuevo» y complete sus datos.");
        }
        return seleccionado;
    }

    private Pedido construirPedido(Cliente cliente) {
        String tipo = cmbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Tipo de pedido: seleccione Torta o Caja de dulces.");
        }

        EstadoPedido estado = pedidoOriginal == null ? EstadoPedido.RECIBIDO : pedidoOriginal.getEstado();
        LocalDate fechaRegistro = dpRegistro.getValue();
        LocalDate fechaEntrega = dpEntrega.getValue();
        String codigo = txtCodigo.getText();
        String descripcion = txtDescripcion.getText();

        if (PedidoTorta.TIPO.equals(tipo)) {
            int porciones = leerEntero(txtPorciones, "Porciones", 10, 40, "20");
            int pisos = leerEntero(txtPisos, "Pisos", 1, 3, "2");
            return new PedidoTorta(cliente, estado, fechaEntrega, fechaRegistro, codigo, descripcion,
                    porciones, pisos, cmbRelleno.getValue(), cmbDecoracion.getValue());
        }

        int unidades = leerEntero(txtUnidades, "Unidades", 6, 24, "12");
        return new PedidoCajaDulces(cliente, estado, fechaEntrega, fechaRegistro, codigo, descripcion,
                unidades, cmbVariedad.getValue(), cmbPresentacion.getValue());
    }

    private int leerEntero(TextField campo, String nombre, int minimo, int maximo, String ejemplo) {
        String texto = campo.getText() == null ? "" : campo.getText().trim();
        String ayuda = nombre + ": ingrese un número entero entre " + minimo + " y " + maximo + " (ejemplo: " + ejemplo + ").";
        if (texto.isEmpty()) {
            throw new IllegalArgumentException(nombre + ": es obligatorio. Ingrese un número entero entre " + minimo + " y " + maximo + " (ejemplo: " + ejemplo + ").");
        }
        try {
            return Integer.parseInt(texto);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(ayuda + " No use letras, decimales ni símbolos.");
        }
    }

    @FXML
    private void cancelar() {
        cerrar();
    }

    private void cerrar() {
        ((Stage) txtCodigo.getScene().getWindow()).close();
    }

    public boolean isGuardado() {
        return guardado;
    }
}
