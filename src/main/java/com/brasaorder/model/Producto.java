package com.brasaorder.model;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

/** Producto del menú de la pollería (modelo con propiedades JavaFX). */
public class Producto {

    public static final String CAT_POLLOS = "POLLOS";
    public static final String CAT_PARRILLAS = "PARRILLAS";
    public static final String CAT_BEBIDAS_EXTRAS = "BEBIDAS_EXTRAS";

    private final IntegerProperty id = new SimpleIntegerProperty();
    private final StringProperty nombre = new SimpleStringProperty("");
    private final StringProperty categoria = new SimpleStringProperty("");
    private final DoubleProperty precio = new SimpleDoubleProperty();
    private final BooleanProperty activo = new SimpleBooleanProperty(true);

    public Producto() {
    }

    public Producto(int id, String nombre, String categoria, double precio, boolean activo) {
        setId(id);
        setNombre(nombre);
        setCategoria(categoria);
        setPrecio(precio);
        setActivo(activo);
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

    public String getNombre() {
        return nombre.get();
    }

    public void setNombre(String valor) {
        nombre.set(valor);
    }

    public StringProperty nombreProperty() {
        return nombre;
    }

    public String getCategoria() {
        return categoria.get();
    }

    public void setCategoria(String valor) {
        categoria.set(valor);
    }

    public StringProperty categoriaProperty() {
        return categoria;
    }

    public double getPrecio() {
        return precio.get();
    }

    public void setPrecio(double valor) {
        precio.set(valor);
    }

    public DoubleProperty precioProperty() {
        return precio;
    }

    public boolean isActivo() {
        return activo.get();
    }

    public void setActivo(boolean valor) {
        activo.set(valor);
    }

    public BooleanProperty activoProperty() {
        return activo;
    }

    @Override
    public String toString() {
        return getNombre();
    }
}
