package com.techlab.productos;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductoRepository extends JpaRepository<Producto, Long> {

    // Consulta derivada: SELECT * FROM producto WHERE LOWER(nombre) LIKE LOWER('%texto%')
    List<Producto> findByNombreContainingIgnoreCase(String nombre);
}
