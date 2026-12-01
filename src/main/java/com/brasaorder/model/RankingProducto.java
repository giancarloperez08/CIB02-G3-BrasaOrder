package com.brasaorder.model;

/** Fila del ranking de productos más vendidos (resultado de consulta, solo lectura). */
public record RankingProducto(int posicion, String nombre, int cantidad, double ingresos) {
}
