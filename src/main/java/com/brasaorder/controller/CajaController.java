package com.brasaorder.controller;

import com.brasaorder.dao.PedidoDAO;
import com.brasaorder.dao.ProductoDAO;
import com.brasaorder.model.DetallePedido;
import com.brasaorder.model.Pedido;
import com.brasaorder.model.Producto;
import javafx.beans.binding.Bindings;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.layout.FlowPane;
import javafx.scene.text.TextAlignment;

import java.sql.SQLException;
import java.util.List;
import java.util.Locale;

/** Controlador de la pantalla de caja: menú táctil, comanda actual y envío a cocina. */
public class CajaController {

    @FXML private FlowPane flowPollos;
    @FXML private FlowPane flowParrillas;
    @FXML private FlowPane flowBebidas;
    @FXML private TableView<DetallePedido> tblComanda;
    @FXML private TableColumn<DetallePedido, String> colProducto;
    @FXML private TableColumn<DetallePedido, Integer> colCantidad;
    @FXML private TableColumn<DetallePedido, Double> colPrecio;
    @FXML private TableColumn<DetallePedido, Double> colSubtotal;
    @FXML private TextArea txtObservaciones;
    @FXML private Label lblSubtotal;
    @FXML private Label lblIgv;
    @FXML private Label lblTotal;

    private final ProductoDAO productoDAO = new ProductoDAO();
    private final PedidoDAO pedidoDAO = new PedidoDAO();
    private final Pedido pedidoActual = new Pedido();

    @FXML
    private void initialize() {
        configurarTabla();
        configurarTotales();
        cargarMenu();
    }

    private void configurarTabla() {
        tblComanda.setItems(pedidoActual.getDetalles());
        tblComanda.setPlaceholder(new Label("Seleccione productos del menú"));

        colProducto.setCellValueFactory(cd -> cd.getValue().nombreProductoProperty());
        colCantidad.setCellValueFactory(cd -> cd.getValue().cantidadProperty().asObject());
        colPrecio.setCellValueFactory(cd -> cd.getValue().precioUnitarioProperty().asObject());
        colSubtotal.setCellValueFactory(cd -> Bindings.createObjectBinding(
                () -> cd.getValue().getSubtotal(),
                cd.getValue().cantidadProperty(),
                cd.getValue().precioUnitarioProperty()));

        colPrecio.setCellFactory(col -> crearCeldaMoneda());
        colSubtotal.setCellFactory(col -> crearCeldaMoneda());
    }

    private TableCell<DetallePedido, Double> crearCeldaMoneda() {
        return new TableCell<DetallePedido, Double>() {
            @Override
            protected void updateItem(Double valor, boolean vacio) {
                super.updateItem(valor, vacio);
                setText(vacio || valor == null ? null : formatearMoneda(valor));
            }
        };
    }

    private void configurarTotales() {
        lblSubtotal.textProperty().bind(Bindings.createStringBinding(
                () -> formatearMoneda(pedidoActual.getSubtotal()), pedidoActual.subtotalProperty()));
        lblIgv.textProperty().bind(Bindings.createStringBinding(
                () -> formatearMoneda(pedidoActual.getIgv()), pedidoActual.igvProperty()));
        lblTotal.textProperty().bind(Bindings.createStringBinding(
                () -> formatearMoneda(pedidoActual.getTotal()), pedidoActual.totalProperty()));
    }

    private void cargarMenu() {
        try {
            llenarPanel(flowPollos, productoDAO.listarActivosPorCategoria(Producto.CAT_POLLOS), "#E67E22");
            llenarPanel(flowParrillas, productoDAO.listarActivosPorCategoria(Producto.CAT_PARRILLAS), "#2C3E50");
            llenarPanel(flowBebidas, productoDAO.listarActivosPorCategoria(Producto.CAT_BEBIDAS_EXTRAS), "#27AE60");
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de base de datos",
                    "No se pudo cargar el menú.\n" + e.getMessage());
        }
    }

    private void llenarPanel(FlowPane panel, List<Producto> productos, String colorFondo) {
        panel.getChildren().clear();
        for (Producto producto : productos) {
            panel.getChildren().add(crearBotonProducto(producto, colorFondo));
        }
    }

    private Button crearBotonProducto(Producto producto, String colorFondo) {
        Button boton = new Button(producto.getNombre() + "\n" + formatearMoneda(producto.getPrecio()));
        boton.setMinSize(180, 90);
        boton.setPrefSize(180, 90);
        boton.setWrapText(true);
        boton.setTextAlignment(TextAlignment.CENTER);
        boton.setStyle("-fx-background-color: " + colorFondo + "; -fx-text-fill: white; "
                + "-fx-font-family: Arial; -fx-font-size: 11pt; -fx-font-weight: bold; "
                + "-fx-background-radius: 8; -fx-cursor: hand;");
        boton.setOnAction(e -> pedidoActual.agregarProducto(producto));
        return boton;
    }

    @FXML
    private void onIncrementar() {
        DetallePedido seleccionado = tblComanda.getSelectionModel().getSelectedItem();
        if (seleccionado != null) {
            pedidoActual.incrementar(seleccionado);
        }
    }

    @FXML
    private void onDecrementar() {
        DetallePedido seleccionado = tblComanda.getSelectionModel().getSelectedItem();
        if (seleccionado != null) {
            pedidoActual.decrementar(seleccionado);
        }
    }

    @FXML
    private void onQuitar() {
        DetallePedido seleccionado = tblComanda.getSelectionModel().getSelectedItem();
        if (seleccionado != null) {
            pedidoActual.quitar(seleccionado);
        }
    }

    @FXML
    private void onLimpiar() {
        pedidoActual.limpiar();
        txtObservaciones.clear();
    }

    @FXML
    private void onEnviarACocina() {
        if (pedidoActual.getDetalles().isEmpty()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Comanda vacía",
                    "Agregue al menos un producto antes de enviar a cocina.");
            return;
        }
        pedidoActual.setObservaciones(txtObservaciones.getText() == null ? "" : txtObservaciones.getText().trim());
        pedidoActual.setEstado(Pedido.ESTADO_PREPARACION);
        pedidoActual.setFechaHora(java.time.LocalDateTime.now());
        try {
            int idPedido = pedidoDAO.insertar(pedidoActual);
            mostrarAlerta(Alert.AlertType.INFORMATION, "Pedido enviado",
                    "El pedido N.° " + idPedido + " fue enviado a cocina.\nTotal: "
                            + formatearMoneda(pedidoActual.getTotal()));
            onLimpiar();
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "No se pudo registrar el pedido",
                    "La operación fue revertida.\n" + e.getMessage());
        }
    }

    private static String formatearMoneda(double valor) {
        return String.format(Locale.US, "S/ %.2f", valor);
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}
