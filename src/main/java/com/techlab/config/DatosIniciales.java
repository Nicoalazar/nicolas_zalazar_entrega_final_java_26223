package com.techlab.config;

import com.techlab.categorias.Categoria;
import com.techlab.categorias.CategoriaRepository;
import com.techlab.productos.Producto;
import com.techlab.productos.ProductoRepository;
import com.techlab.usuarios.Usuario;
import com.techlab.usuarios.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * Carga datos de prueba al arrancar la aplicación, solo si la base está vacía.
 * CommandLineRunner: Spring ejecuta run() una vez, cuando la app terminó de levantar.
 */
@Component
public class DatosIniciales implements CommandLineRunner {

    private final CategoriaRepository categoriaRepository;
    private final ProductoRepository productoRepository;
    private final UsuarioRepository usuarioRepository;

    @Autowired
    public DatosIniciales(CategoriaRepository categoriaRepository, ProductoRepository productoRepository,
                          UsuarioRepository usuarioRepository) {
        this.categoriaRepository = categoriaRepository;
        this.productoRepository = productoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    public void run(String... args) {
        if (categoriaRepository.count() == 0 && productoRepository.count() == 0) {
            cargarCatalogo();
        }
        if (usuarioRepository.count() == 0) {
            usuarioRepository.save(new Usuario(null, "Juan Pérez", "juan@techlab.com"));
            usuarioRepository.save(new Usuario(null, "Ana Gómez", "ana@techlab.com"));
        }
    }

    private void cargarCatalogo() {
        Categoria cafes = categoriaRepository.save(new Categoria(null, "Cafés"));
        Categoria bebidas = categoriaRepository.save(new Categoria(null, "Bebidas"));
        Categoria comidas = categoriaRepository.save(new Categoria(null, "Comidas"));
        Categoria accesorios = categoriaRepository.save(new Categoria(null, "Accesorios"));

        guardar("Café Premium", 12.50, "Café colombiano tostado, en grano, 500 g", 100, cafes);
        guardar("Café Descafeinado", 10.00, "Café descafeinado molido, 250 g", 40, cafes);
        guardar("Espresso Blend", 15.75, "Mezcla especial para máquinas de espresso, 1 kg", 25, cafes);
        guardar("Té Verde", 6.20, "Caja de 20 saquitos de té verde", 60, bebidas);
        guardar("Agua Mineral", 2.00, "Botella de 500 ml sin gas", 200, bebidas);
        guardar("Medialunas x6", 8.40, "Media docena de medialunas de manteca", 30, comidas);
        guardar("Alfajor de Maicena", 3.10, "Alfajor artesanal con dulce de leche", 50, comidas);
        guardar("Taza de Cerámica", 9.90, "Taza de 300 ml con logo TechLab", 15, accesorios);
        guardar("Prensa Francesa", 35.00, "Cafetera de émbolo de 1 litro", 5, accesorios);
    }

    private void guardar(String nombre, Double precio, String descripcion, Integer stock, Categoria categoria) {
        Producto producto = new Producto();
        producto.setNombre(nombre);
        producto.setPrecio(precio);
        producto.setDescripcion(descripcion);
        producto.setStock(stock);
        producto.setCategoria(categoria);
        producto.setImagenUrl("https://placehold.co/300x200?text=" + nombre.replace(" ", "+"));
        productoRepository.save(producto);
    }
}
