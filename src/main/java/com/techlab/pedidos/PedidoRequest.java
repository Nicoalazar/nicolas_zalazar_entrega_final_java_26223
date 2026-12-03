package com.techlab.pedidos;

import java.util.List;

public record PedidoRequest(Long usuarioId, List<ItemPedidoRequest> itemsPedido) {
}
