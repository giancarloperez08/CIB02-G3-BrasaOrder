package com.brasaorder.model;

import javafx.beans.Observable;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.time.LocalDateTime;

/**
 * Pedido (comanda). Mantiene sus detalles y recalcula automáticamente
 * Subtotal, IGV (18%) y Total cada vez que cambia la lista o alguna línea.
 */
public class Pedido {

    public static final String ESTADO_PREPARACION = "PREPARACION";
    public static final String ESTADO_LISTO = "LISTO";
    public static final String ESTADO_ENTREGADO = "ENTREGADO";
    public static final double IGV_TASA = 0.18;

    private final IntegerProperty id = new SimpleIntegerProperty();
    private final ObjectProperty<LocalDateTime> fechaHora = new SimpleObjectProperty<>(LocalDateTime.now());
    private final StringProperty estado = new SimpleStringProperty(ESTADO_PREPARACION);
    private final StringProperty observaciones = new SimpleStringProperty("");
    private final DoubleProperty subtotal = new SimpleDoubleProperty();
    private final DoubleProperty igv = new SimpleDoubleProperty();
    private final DoubleProperty total = new SimpleDoubleProperty();
    private final ObservableList<DetallePedido> detalles;

    public Pedido() {
        detalles = FXCollections.observableArrayList(
                d -> new Observable[]{d.cantidadProperty(), d.precioUnitarioProperty()});
        detalles.addListener((javafx.collections.ListChangeListener<DetallePedido>) cambio -> recalcular());
    }

    public static boolean esEstadoValido(String valor) {
        return ESTADO_PREPARACION.equals(valor)
                || ESTADO_LISTO.equals(valor)
                || ESTADO_ENTREGADO.equals(valor);
    }

    /** Agrega una unidad del producto; si ya existe en la comanda incrementa su cantidad. */
    public void agregarProducto(Producto producto) {
        for (DetallePedido d : detalles) {
            if (d.getIdProducto() == producto.getId()) {
                d.setCantidad(d.getCantidad() + 1);
                return;
            }
        }
        detalles.add(new DetallePedido(producto.getId(), producto.getNombre(), 1, producto.getPrecio()));
    }

    public void incrementar(DetallePedido detalle) {
        detalle.setCantidad(detalle.getCantidad() + 1);
    }

    /** Resta una unidad; si queda en cero elimina la línea. */
    public void decrementar(DetallePedido detalle) {
        if (detalle.getCantidad() <= 1) {
            detalles.remove(detalle);
        } else {
            detalle.setCantidad(detalle.getCantidad() - 1);
        }
    }

    public void quitar(DetallePedido detalle) {
        detalles.remove(detalle);
    }

    /** Reinicia el pedido para una nueva comanda. */
    public void limpiar() {
        detalles.clear();
        setId(0);
        setObservaciones("");
        setEstado(ESTADO_PREPARACION);
        setFechaHora(LocalDateTime.now());
    }

    /** Recalcula Subtotal, IGV (18%) y Total a partir de los detalles. */
    public void recalcular() {
        double suma = 0.0;
        for (DetallePedido d : detalles) {
            suma += d.getSubtotal();
        }
        double sub = redondear(suma);
        double impuesto = redondear(sub * IGV_TASA);
        subtotal.set(sub);
        igv.set(impuesto);
        total.set(redondear(sub + impuesto));
    }

    private static double redondear(double valor) {
        return Math.round(valor * 100.0) / 100.0;
    }

    public int getId() {
        return id.get();
    }

    public void setId(int valor) {
        id.set(valor);
    }

    public IntegerProperty idProperty() {
        return id;
    }

    public LocalDateTime getFechaHora() {
        return fechaHora.get();
    }

    public void setFechaHora(LocalDateTime valor) {
        fechaHora.set(valor);
    }

    public ObjectProperty<LocalDateTime> fechaHoraProperty() {
        return fechaHora;
    }

    public String getEstado() {
        return estado.get();
    }

    public void setEstado(String valor) {
        if (!esEstadoValido(valor)) {
            throw new IllegalArgumentException("Estado de pedido no válido: " + valor);
        }
        estado.set(valor);
    }

    public StringProperty estadoProperty() {
        return estado;
    }

    public String getObservaciones() {
        return observaciones.get();
    }

    public void setObservaciones(String valor) {
        observaciones.set(valor == null ? "" : valor);
    }

    public StringProperty observacionesProperty() {
        return observaciones;
    }

    public double getSubtotal() {
        return subtotal.get();
    }

    public DoubleProperty subtotalProperty() {
        return subtotal;
    }

    public double getIgv() {
        return igv.get();
    }

    public DoubleProperty igvProperty() {
        return igv;
    }

    public double getTotal() {
        return total.get();
    }

    public DoubleProperty totalProperty() {
        return total;
    }

    public ObservableList<DetallePedido> getDetalles() {
        return detalles;
    }
}
