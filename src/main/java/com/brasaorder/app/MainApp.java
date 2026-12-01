package com.brasaorder.app;

import com.brasaorder.config.ConexionBD;
import com.brasaorder.controller.CocinaController;
import com.brasaorder.controller.DashboardController;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.util.Objects;

/** Punto de entrada de BrasaOrder - Pollería Shaddai. */
public class MainApp extends Application {

    private CocinaController cocinaController;
    private DashboardController dashboardController;

    @Override
    public void start(Stage escenario) throws IOException {
        FXMLLoader cargadorCaja = crearCargador("/views/CajaView.fxml");
        Parent vistaCaja = cargadorCaja.load();

        FXMLLoader cargadorCocina = crearCargador("/views/CocinaView.fxml");
        Parent vistaCocina = cargadorCocina.load();
        cocinaController = cargadorCocina.getController();

        FXMLLoader cargadorDashboard = crearCargador("/views/DashboardView.fxml");
        Parent vistaDashboard = cargadorDashboard.load();
        dashboardController = cargadorDashboard.getController();

        Tab tabCaja = new Tab("CAJA", vistaCaja);
        Tab tabCocina = new Tab("COCINA", vistaCocina);
        Tab tabDashboard = new Tab("DASHBOARD", vistaDashboard);

        TabPane pestanas = new TabPane(tabCaja, tabCocina, tabDashboard);
        pestanas.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        pestanas.setStyle("-fx-font-family: Arial; -fx-font-size: 11pt; -fx-font-weight: bold;");
        pestanas.getSelectionModel().selectedItemProperty().addListener((obs, anterior, actual) -> {
            if (actual == tabCocina) {
                cocinaController.refrescar();
            } else if (actual == tabDashboard) {
                dashboardController.refrescar();
            }
        });

        Label titulo = new Label("BrasaOrder  |  Pollería Shaddai - San Martín de Porres");
        titulo.setStyle("-fx-text-fill: white; -fx-font-family: Arial; -fx-font-size: 16pt; -fx-font-weight: bold;");
        BorderPane cabecera = new BorderPane(titulo);
        cabecera.setPadding(new Insets(12, 20, 12, 20));
        cabecera.setStyle("-fx-background-color: #2C3E50;");
        BorderPane.setAlignment(titulo, javafx.geometry.Pos.CENTER_LEFT);

        BorderPane raiz = new BorderPane();
        raiz.setTop(cabecera);
        raiz.setCenter(pestanas);
        raiz.setStyle("-fx-font-family: Arial; -fx-font-size: 11pt;");

        escenario.setTitle("BrasaOrder - Pollería Shaddai");
        escenario.setScene(new Scene(raiz, 1280, 760));
        escenario.setMinWidth(1100);
        escenario.setMinHeight(680);
        escenario.show();
    }

    private FXMLLoader crearCargador(String ruta) {
        URL url = MainApp.class.getResource(ruta);
        return new FXMLLoader(Objects.requireNonNull(url, "No se encontró el recurso " + ruta));
    }

    @Override
    public void stop() {
        if (cocinaController != null) {
            cocinaController.detener();
        }
        ConexionBD.getInstancia().cerrar();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
