package com.brasaorder.controller;

import com.brasaorder.dao.PedidoDAO;
import com.brasaorder.model.DetallePedido;
import com.brasaorder.model.Pedido;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.SplitPane;
import javafx.util.Duration;

import java.sql.SQLException;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/** Controlador de la pantalla de cocina: SplitPane 50/50 con comandas en preparación y listas. */
public class CocinaController {

    private static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("HH:mm:ss");

    @FXML private SplitPane splitCocina;
    @FXML private ListView<String> lstPreparacion;
    @FXML private ListView<String> lstListas;
    @FXML private Label lblEstadoConexion;

    private final PedidoDAO pedidoDAO = new PedidoDAO();
    private final List<Pedido> pedidosPreparacion = new ArrayList<>();
    private final List<Pedido> pedidosListos = new ArrayList<>();
    private Timeline autoRefresco;

    @FXML
    private void initialize() {
        configurarLista(lstPreparacion);
        configurarLista(lstListas);
        Platform.runLater(() -> splitCocina.setDividerPositions(0.5));

        refrescar();

        autoRefresco = new Timeline(new KeyFrame(Duration.seconds(10), e -> refrescar()));
        autoRefresco.setCycleCount(Timeline.INDEFINITE);
        autoRefresco.play();
    }

    private void configurarLista(ListView<String> lista) {
        lista.setPlaceholder(new Label("Sin comandas"));
        lista.setCellFactory(lv -> new ListCell<String>() {
            @Override
            protected void updateItem(String texto, boolean vacio) {
                super.updateItem(texto, vacio);
                if (vacio || texto == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    setText(texto);
                    setWrapText(true);
                    setPrefWidth(0);
                    setStyle("-fx-font-family: Arial; -fx-font-size: 11pt; -fx-padding: 10;");
                }
            }
        });
    }

    /** Recarga ambas listas desde la base de datos conservando la selección actual. */
    public void refrescar() {
        int idSeleccionPrep = idSeleccionado(lstPreparacion, pedidosPreparacion);
        int idSeleccionListo = idSeleccionado(lstListas, pedidosListos);
        try {
            List<Pedido> enPreparacion = pedidoDAO.listarPorEstado(Pedido.ESTADO_PREPARACION);
            List<Pedido> listos = pedidoDAO.listarPorEstado(Pedido.ESTADO_LISTO);

            pedidosPreparacion.clear();
            pedidosPreparacion.addAll(enPreparacion);
            pedidosListos.clear();
            pedidosListos.addAll(listos);

            lstPreparacion.getItems().setAll(construirTextos(pedidosPreparacion));
            lstListas.getItems().setAll(construirTextos(pedidosListos));

            restaurarSeleccion(lstPreparacion, pedidosPreparacion, idSeleccionPrep);
            restaurarSeleccion(lstListas, pedidosListos, idSeleccionListo);

            lblEstadoConexion.setStyle("-fx-text-fill: #BDC3C7;");
            lblEstadoConexion.setText("Última actualización: " + LocalTime.now().format(FORMATO_HORA));
        } catch (SQLException e) {
            lblEstadoConexion.setStyle("-fx-text-fill: #E74C3C;");
            lblEstadoConexion.setText("Sin conexión a la base de datos: " + e.getMessage());
        }
    }

    @FXML
    private void onActualizar() {
        refrescar();
    }

    @FXML
    private void onMarcarListo() {
        cambiarEstado(lstPreparacion, pedidosPreparacion, Pedido.ESTADO_LISTO);
    }

    @FXML
    private void onMarcarEntregado() {
        cambiarEstado(lstListas, pedidosListos, Pedido.ESTADO_ENTREGADO);
    }

    private void cambiarEstado(ListView<String> lista, List<Pedido> pedidos, String nuevoEstado) {
        int indice = lista.getSelectionModel().getSelectedIndex();
        if (indice < 0 || indice >= pedidos.size()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Seleccione una comanda",
                    "Seleccione una comanda de la lista antes de cambiar su estado.");
            return;
        }
        Pedido pedido = pedidos.get(indice);
        try {
            if (!pedidoDAO.actualizarEstado(pedido.getId(), nuevoEstado)) {
                mostrarAlerta(Alert.AlertType.WARNING, "Pedido no encontrado",
                        "El pedido N.° " + pedido.getId() + " ya no existe en la base de datos.");
            }
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de base de datos",
                    "No se pudo actualizar el estado del pedido.\n" + e.getMessage());
        }
        refrescar();
    }

    private List<String> construirTextos(List<Pedido> pedidos) {
        List<String> textos = new ArrayList<>();
        for (Pedido pedido : pedidos) {
            StringBuilder sb = new StringBuilder();
            sb.append("PEDIDO N.° ").append(pedido.getId())
                    .append("  -  ").append(pedido.getFechaHora().toLocalTime().format(FORMATO_HORA));
            for (DetallePedido d : pedido.getDetalles()) {
                sb.append("\n   ").append(d.getCantidad()).append(" x ").append(d.getNombreProducto());
            }
            String obs = pedido.getObservaciones();
            if (obs != null && !obs.isBlank()) {
                sb.append("\n   OBS: ").append(obs);
            }
            textos.add(sb.toString());
        }
        return textos;
    }

    private int idSeleccionado(ListView<String> lista, List<Pedido> pedidos) {
        int indice = lista.getSelectionModel().getSelectedIndex();
        return (indice >= 0 && indice < pedidos.size()) ? pedidos.get(indice).getId() : -1;
    }

    private void restaurarSeleccion(ListView<String> lista, List<Pedido> pedidos, int idPedido) {
        if (idPedido < 0) {
            return;
        }
        for (int i = 0; i < pedidos.size(); i++) {
            if (pedidos.get(i).getId() == idPedido) {
                lista.getSelectionModel().select(i);
                return;
            }
        }
    }

    /** Detiene el refresco automático (se invoca al cerrar la aplicación). */
    public void detener() {
        if (autoRefresco != null) {
            autoRefresco.stop();
        }
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}
