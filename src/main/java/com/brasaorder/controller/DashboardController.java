package com.brasaorder.controller;

import com.brasaorder.dao.PedidoDAO;
import com.brasaorder.model.RankingProducto;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

/** Controlador del panel analítico: ranking de productos más vendidos por periodo. */
public class DashboardController {

    private static final String PERIODO_DIA = "Ventas del Día";
    private static final String PERIODO_SEMANA = "Ventas de la Semana";
    private static final String PERIODO_MES = "Ventas del Mes";
    private static final int MAX_BARRAS = 10;

    @FXML private ComboBox<String> cmbPeriodo;
    @FXML private Label lblResumen;
    @FXML private BarChart<String, Number> chartVentas;
    @FXML private CategoryAxis ejeX;
    @FXML private NumberAxis ejeY;
    @FXML private TableView<RankingProducto> tblRanking;
    @FXML private TableColumn<RankingProducto, Integer> colPosicion;
    @FXML private TableColumn<RankingProducto, String> colProducto;
    @FXML private TableColumn<RankingProducto, Integer> colCantidad;
    @FXML private TableColumn<RankingProducto, Double> colIngresos;

    private final PedidoDAO pedidoDAO = new PedidoDAO();

    @FXML
    private void initialize() {
        cmbPeriodo.getItems().setAll(PERIODO_DIA, PERIODO_SEMANA, PERIODO_MES);

        colPosicion.setCellValueFactory(cd -> new ReadOnlyObjectWrapper<>(cd.getValue().posicion()));
        colProducto.setCellValueFactory(cd -> new ReadOnlyObjectWrapper<>(cd.getValue().nombre()));
        colCantidad.setCellValueFactory(cd -> new ReadOnlyObjectWrapper<>(cd.getValue().cantidad()));
        colIngresos.setCellValueFactory(cd -> new ReadOnlyObjectWrapper<>(cd.getValue().ingresos()));
        colIngresos.setCellFactory(col -> new TableCell<RankingProducto, Double>() {
            @Override
            protected void updateItem(Double valor, boolean vacio) {
                super.updateItem(valor, vacio);
                setText(vacio || valor == null ? null : String.format(Locale.US, "S/ %.2f", valor));
            }
        });
        tblRanking.setPlaceholder(new Label("Sin ventas en el periodo seleccionado"));

        chartVentas.setAnimated(false);
        ejeX.setAnimated(false);
        ejeX.setTickLabelRotation(30);
        chartVentas.setLegendVisible(false);

        cmbPeriodo.valueProperty().addListener((obs, anterior, nuevo) -> refrescar());
        cmbPeriodo.getSelectionModel().selectFirst();
    }

    /** Recalcula el ranking y el gráfico para el periodo seleccionado. */
    public void refrescar() {
        String periodo = cmbPeriodo.getValue();
        if (periodo == null) {
            return;
        }
        try {
            List<RankingProducto> ranking = pedidoDAO.obtenerRankingDesde(calcularDesde(periodo));
            tblRanking.setItems(FXCollections.observableArrayList(ranking));
            dibujarGrafico(ranking);

            double ingresos = 0.0;
            int unidades = 0;
            for (RankingProducto fila : ranking) {
                ingresos += fila.ingresos();
                unidades += fila.cantidad();
            }
            lblResumen.setText(String.format(Locale.US,
                    "%s  |  Unidades vendidas: %d  |  Ingresos (sin IGV): S/ %.2f",
                    periodo, unidades, ingresos));
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de base de datos",
                    "No se pudo cargar el ranking de ventas.\n" + e.getMessage());
        }
    }

    private LocalDateTime calcularDesde(String periodo) {
        LocalDate hoy = LocalDate.now();
        return switch (periodo) {
            case PERIODO_SEMANA -> hoy.minusDays(6).atStartOfDay();
            case PERIODO_MES -> hoy.withDayOfMonth(1).atStartOfDay();
            default -> hoy.atStartOfDay();
        };
    }

    private void dibujarGrafico(List<RankingProducto> ranking) {
        XYChart.Series<String, Number> serie = new XYChart.Series<>();
        serie.setName("Unidades vendidas");
        int limite = Math.min(MAX_BARRAS, ranking.size());
        for (int i = 0; i < limite; i++) {
            RankingProducto fila = ranking.get(i);
            XYChart.Data<String, Number> dato = new XYChart.Data<>(fila.nombre(), fila.cantidad());
            dato.nodeProperty().addListener((obs, anterior, nodo) -> {
                if (nodo != null) {
                    nodo.setStyle("-fx-bar-fill: #E67E22;");
                }
            });
            serie.getData().add(dato);
        }
        chartVentas.getData().clear();
        chartVentas.getData().add(serie);
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}
