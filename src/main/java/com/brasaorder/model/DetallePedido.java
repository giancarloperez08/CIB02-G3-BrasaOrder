package com.brasaorder.model;

import javafx.beans.property.DoubleProperty;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

/** Línea de un pedido: vincula un producto con su cantidad y precio unitario. */
public class DetallePedido {

    private final IntegerProperty idProducto = new SimpleIntegerProperty();
    private final StringProperty nombreProducto = new SimpleStringProperty("");
    private final IntegerProperty cantidad = new SimpleIntegerProperty(1);
    private final DoubleProperty precioUnitario = new SimpleDoubleProperty();

    public DetallePedido() {
    }

    public DetallePedido(int idProducto, String nombreProducto, int cantidad, double precioUnitario) {
        setIdProducto(idProducto);
        setNombreProducto(nombreProducto);
        setCantidad(cantidad);
        setPrecioUnitario(precioUnitario);
    }

    public int getIdProducto() {
        return idProducto.get();
    }

    public void setIdProducto(int valor) {
        idProducto.set(valor);
    }

    public IntegerProperty idProductoProperty() {
        return idProducto;
    }

    public String getNombreProducto() {
        return nombreProducto.get();
    }

    public void setNombreProducto(String valor) {
        nombreProducto.set(valor);
    }

    public StringProperty nombreProductoProperty() {
        return nombreProducto;
    }

    public int getCantidad() {
        return cantidad.get();
    }

    public void setCantidad(int valor) {
        cantidad.set(valor);
    }

    public IntegerProperty cantidadProperty() {
        return cantidad;
    }

    public double getPrecioUnitario() {
        return precioUnitario.get();
    }

    public void setPrecioUnitario(double valor) {
        precioUnitario.set(valor);
    }

    public DoubleProperty precioUnitarioProperty() {
        return precioUnitario;
    }

    /** Subtotal de la línea (cantidad x precio unitario), redondeado a 2 decimales. */
    public double getSubtotal() {
        return Math.round(getCantidad() * getPrecioUnitario() * 100.0) / 100.0;
    }
}
