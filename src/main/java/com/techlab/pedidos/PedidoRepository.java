package com.techlab.pedidos;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PedidoRepository extends JpaRepository<Pedido, Long> {

    // Consulta derivada: Spring arma el SELECT a partir del nombre del método
    // (SELECT * FROM pedido WHERE usuario_id = ?)
    List<Pedido> findByUsuarioId(Long usuarioId);
}
