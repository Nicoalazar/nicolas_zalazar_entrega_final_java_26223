package com.techlab.productos;

import java.util.List;
import java.util.Optional;

public interface ProductoService {
    List<Producto> listarProductos();

    Optional<Producto> obtenerProductoPorId(Long id);

    List<Producto> buscarPorNombre(String nombre);

    Producto guardarProducto(ProductoRequest request);

    Producto actualizarProducto(Long id, ProductoRequest request);

    void eliminarProducto(Long id);
}
