package com.techlab.productos;

public record ProductoRequest(String nombre, String descripcion, Double precio, Long categoriaId, String imagenUrl, Integer stock) {
}
