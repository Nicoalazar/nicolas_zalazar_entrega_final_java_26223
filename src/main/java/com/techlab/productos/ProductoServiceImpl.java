package com.techlab.productos;

import com.techlab.categorias.Categoria;
import com.techlab.categorias.CategoriaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ProductoServiceImpl implements ProductoService {

    private final ProductoRepository productoRepository;
    private final CategoriaService categoriaService;

    @Autowired
    public ProductoServiceImpl(ProductoRepository productoRepository, CategoriaService categoriaService) {
        this.productoRepository = productoRepository;
        this.categoriaService = categoriaService;
    }

    @Override
    public List<Producto> listarProductos() {
        return productoRepository.findAll();
    }

    @Override
    public Optional<Producto> obtenerProductoPorId(Long id) {
        return productoRepository.findById(id);
    }

    @Override
    public List<Producto> buscarPorNombre(String nombre) {
        return productoRepository.findByNombreContainingIgnoreCase(nombre);
    }

    @Override
    public Producto guardarProducto(ProductoRequest request) {
        Producto producto = aEntidad(request);
        return productoRepository.save(producto);
    }

    @Override
    public Producto actualizarProducto(Long id, ProductoRequest request) {
        Producto producto = aEntidad(request);
        producto.setId(id);
        return productoRepository.save(producto);
    }

    @Override
    public void eliminarProducto(Long id) {
        productoRepository.deleteById(id);
    }

    private Producto aEntidad(ProductoRequest request) {
        validar(request);
        Categoria categoria = categoriaService.obtenerCategoriaPorId(request.categoriaId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "No existe categoria con id " + request.categoriaId()));
        Producto producto = new Producto();
        producto.setNombre(request.nombre());
        producto.setPrecio(request.precio());
        producto.setDescripcion(request.descripcion());
        producto.setStock(request.stock());
        producto.setImagenUrl(request.imagenUrl());
        producto.setCategoria(categoria);
        return producto;
    }

    // Reglas de negocio: si algo no se cumple, el ManejadorGlobalExcepciones responde 400
    private void validar(ProductoRequest request) {
        if (request.nombre() == null || request.nombre().isBlank()) {
            throw new IllegalArgumentException("El nombre del producto es obligatorio");
        }
        if (request.precio() == null || request.precio() < 0) {
            throw new IllegalArgumentException("El precio es obligatorio y no puede ser negativo");
        }
        if (request.stock() == null || request.stock() < 0) {
            throw new IllegalArgumentException("El stock es obligatorio y no puede ser negativo");
        }
        if (request.categoriaId() == null) {
            throw new IllegalArgumentException("El producto debe indicar el categoriaId");
        }
    }
}
