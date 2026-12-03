package com.techlab.pedidos;

import java.util.List;
import java.util.Optional;

public interface PedidoService {
    List<Pedido> listarPedidos();

    Optional<Pedido> obtenerPedidoPorId(Long id);

    List<Pedido> listarPedidosDeUsuario(Long usuarioId);

    Pedido crearPedido(PedidoRequest request);

    Pedido cambiarEstado(Long id, EstadoPedido estado);
}
