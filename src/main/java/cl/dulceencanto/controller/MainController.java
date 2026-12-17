package cl.dulceencanto.controller;

import cl.dulceencanto.dao.ClienteDAOImpl;
import cl.dulceencanto.dao.PedidoDAOImpl;
import cl.dulceencanto.model.Pedido;
import cl.dulceencanto.repository.ClienteRepository;
import cl.dulceencanto.repository.PedidoRepository;
import cl.dulceencanto.service.PedidoService;
import cl.dulceencanto.util.Interfaz;

import javafx.beans.property.ReadOnlyDoubleWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Locale;

public class MainController {

    @FXML private TextField txtBuscar;
    @FXML private Button btnEditar;
    @FXML private Button btnAvanzar;
    @FXML private Button btnEliminar;
    @FXML private TableView<Pedido> tablaPedidos;
    @FXML private TableColumn<Pedido, String> colCodigo;
    @FXML private TableColumn<Pedido, String> colTipo;
    @FXML private TableColumn<Pedido, String> colCliente;
    @FXML private TableColumn<Pedido, String> colEstado;
    @FXML private TableColumn<Pedido, Number> colPrecio;
    @FXML private Label lblEstado;

    private PedidoService pedidoService;
    private ObservableList<Pedido> listaPedidos;
    private FilteredList<Pedido> pedidosFiltrados;

    @FXML
    private void initialize() {
        pedidoService = new PedidoService(
                new PedidoRepository(new PedidoDAOImpl()),
                new ClienteRepository(new ClienteDAOImpl())
        );

        listaPedidos = FXCollections.observableArrayList();
        pedidosFiltrados = new FilteredList<>(listaPedidos, pedido -> true);
        SortedList<Pedido> pedidosOrdenados = new SortedList<>(pedidosFiltrados);
        pedidosOrdenados.comparatorProperty().bind(tablaPedidos.comparatorProperty());

        colCodigo.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getCodigo()));
        colTipo.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getTipo()));
        colCliente.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getCliente().getNombre()));
        colEstado.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getEstado().getEtiqueta()));
        colPrecio.setCellValueFactory(c -> new ReadOnlyDoubleWrapper(c.getValue().getPrecio()));
        colPrecio.setCellFactory(columna -> new TableCell<>() {
            @Override
            protected void updateItem(Number valor, boolean vacio) {
                super.updateItem(valor, vacio);
                Pedido pedido = getTableRow() == null ? null : getTableRow().getItem();
                if (vacio || valor == null || pedido == null) {
                    setText(null);
                    return;
                }
                String texto = Interfaz.moneda(valor.doubleValue());
                if (pedido.getPorcentajeDescuento() > 0) {
                    texto += "  (-" + Math.round(pedido.getPorcentajeDescuento() * 100) + "%)";
                }
                setText(texto);
            }
        });

        tablaPedidos.setItems(pedidosOrdenados);
        tablaPedidos.setPlaceholder(new Label("No hay pedidos para mostrar."));

        txtBuscar.textProperty().addListener((obs, anterior, texto) -> aplicarBusqueda(texto));

        btnEditar.disableProperty().bind(tablaPedidos.getSelectionModel().selectedItemProperty().isNull());
        btnAvanzar.disableProperty().bind(tablaPedidos.getSelectionModel().selectedItemProperty().isNull());
        btnEliminar.disableProperty().bind(tablaPedidos.getSelectionModel().selectedItemProperty().isNull());

        tablaPedidos.setOnMouseClicked(evento -> {
            if (evento.getClickCount() == 2 && tablaPedidos.getSelectionModel().getSelectedItem() != null) {
                editarPedido();
            }
        });

        cargarPedidos();
    }

    private void aplicarBusqueda(String texto) {
        String filtro = texto == null ? "" : texto.trim().toLowerCase(Locale.ROOT);
        pedidosFiltrados.setPredicate(pedido -> filtro.isEmpty()
                || pedido.getCodigo().toLowerCase(Locale.ROOT).contains(filtro)
                || pedido.getCliente().getNombre().toLowerCase(Locale.ROOT).contains(filtro));
    }

    private void cargarPedidos() {
        try {
            listaPedidos.setAll(pedidoService.listarPedidos());
            lblEstado.setText(listaPedidos.size() + " pedido(s) cargado(s) desde la base de datos.");
        } catch (Exception e) {
            lblEstado.setText("No se pudo conectar con la base de datos.");
            Interfaz.error("Error de base de datos", "No se pudieron cargar los pedidos.",
                    "Verifique que MySQL esté iniciado en XAMPP y que exista la base dulce_encanto (ejecute sql/schema.sql).");
        }
    }

    @FXML
    private void nuevoPedido() {
        if (abrirFormulario(null)) {
            cargarPedidos();
            lblEstado.setText("Pedido registrado. Los descuentos por cantidad se recalcularon.");
        }
    }

    @FXML
    private void editarPedido() {
        Pedido seleccionado = tablaPedidos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            Interfaz.advertencia("Atención", "Seleccione un pedido de la tabla para editarlo.");
            return;
        }
        if (abrirFormulario(seleccionado)) {
            cargarPedidos();
            lblEstado.setText("Pedido " + seleccionado.getCodigo() + " actualizado.");
        }
    }

    @FXML
    private void avanzarEstado() {
        Pedido seleccionado = tablaPedidos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            Interfaz.advertencia("Atención", "Seleccione un pedido de la tabla para avanzar su estado.");
            return;
        }
        try {
            if (!pedidoService.avanzarEstado(seleccionado)) {
                Interfaz.informacion("Pedido entregado", "El pedido " + seleccionado.getCodigo() + " ya está en el estado final (Entregado).");
                return;
            }
            cargarPedidos();
            lblEstado.setText("Pedido " + seleccionado.getCodigo() + " ahora está en estado: " + seleccionado.getEstado().getEtiqueta() + ".");
        } catch (Exception e) {
            Interfaz.error("Error", "No se pudo cambiar el estado.", e.getMessage());
        }
    }

    @FXML
    private void eliminarPedido() {
        Pedido seleccionado = tablaPedidos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            Interfaz.advertencia("Atención", "Seleccione un pedido de la tabla para eliminarlo.");
            return;
        }
        boolean confirmado = Interfaz.confirmar(
                "Confirmar eliminación",
                "Eliminar pedido " + seleccionado.getCodigo(),
                "¿Desea eliminar el pedido de " + seleccionado.getCliente().getNombre() + "? Esta acción no se puede deshacer.");
        if (!confirmado) {
            return;
        }
        try {
            pedidoService.eliminar(seleccionado);
            cargarPedidos();
            lblEstado.setText("Pedido " + seleccionado.getCodigo() + " eliminado. Los descuentos por cantidad se recalcularon.");
        } catch (Exception e) {
            Interfaz.error("Error al eliminar", "No se pudo eliminar el pedido.", e.getMessage());
        }
    }

    private boolean abrirFormulario(Pedido pedido) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/cl/dulceencanto/view/pedido-form.fxml"));
            Parent raiz = loader.load();
            PedidoFormController controlador = loader.getController();
            controlador.configurar(pedidoService, pedido);

            Scene escena = new Scene(raiz);
            escena.getStylesheets().add(Interfaz.HOJA_ESTILOS);

            Stage ventana = new Stage();
            ventana.initOwner(tablaPedidos.getScene().getWindow());
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.setTitle(pedido == null ? "Nuevo pedido" : "Editar pedido " + pedido.getCodigo());
            ventana.setScene(escena);
            ventana.showAndWait();

            return controlador.isGuardado();
        } catch (IOException e) {
            Interfaz.error("Error", "No se pudo abrir el formulario.", e.getMessage());
            return false;
        } catch (RuntimeException e) {
            Interfaz.error("Error de base de datos", "No se pudo abrir el formulario.",
                    "Verifique que MySQL esté iniciado en XAMPP.");
            return false;
        }
    }
}
