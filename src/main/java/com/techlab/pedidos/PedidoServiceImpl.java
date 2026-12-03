package com.techlab.pedidos;

import com.techlab.excepciones.RecursoNoEncontradoException;
import com.techlab.excepciones.StockInsuficienteException;
import com.techlab.productos.Producto;
import com.techlab.productos.ProductoService;
import com.techlab.usuarios.Usuario;
import com.techlab.usuarios.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class PedidoServiceImpl implements PedidoService {

    private final PedidoRepository pedidoRepository;
    private final ProductoService productoService;
    private final UsuarioService usuarioService;

    @Autowired
    public PedidoServiceImpl(PedidoRepository pedidoRepository, ProductoService productoService,
                             UsuarioService usuarioService) {
        this.pedidoRepository = pedidoRepository;
        this.productoService = productoService;
        this.usuarioService = usuarioService;
    }

    @Override
    public List<Pedido> listarPedidos() {
        return pedidoRepository.findAll();
    }

    @Override
    public Optional<Pedido> obtenerPedidoPorId(Long id) {
        return pedidoRepository.findById(id);
    }

    @Override
    public List<Pedido> listarPedidosDeUsuario(Long usuarioId) {
        return pedidoRepository.findByUsuarioId(usuarioId);
    }

    /**
     * Crea un pedido en dos fases, como en la preentrega:
     * 1) valida todo (usuario, productos, cantidades y stock) sin modificar nada;
     * 2) recién entonces descuenta el stock y guarda el pedido.
     * Por @Transactional, si algo falla en el medio, la base vuelve al estado anterior.
     */
    @Override
    @Transactional
    public Pedido crearPedido(PedidoRequest request) {
        if (request.usuarioId() == null) {
            throw new IllegalArgumentException("El pedido debe indicar el usuarioId");
        }
        if (request.itemsPedido() == null || request.itemsPedido().isEmpty()) {
            throw new IllegalArgumentException("El pedido debe tener al menos un producto");
        }

        Usuario usuario = usuarioService.obtenerUsuarioPorId(request.usuarioId())
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe el usuario con id " + request.usuarioId()));

        // ---------- Fase 1: validar ----------
        // Si el mismo producto aparece en varios ítems, se suman sus cantidades
        // (equivale a cantidadTotalDe de la preentrega).
        Map<Long, Producto> productos = new LinkedHashMap<>();
        Map<Long, Integer> cantidadTotalPorProducto = new LinkedHashMap<>();

        for (ItemPedidoRequest item : request.itemsPedido()) {
            if (item.productoId() == null) {
                throw new IllegalArgumentException("Cada ítem debe indicar el productoId");
            }
            if (item.cantidad() == null || item.cantidad() <= 0) {
                throw new IllegalArgumentException(
                        "La cantidad del producto " + item.productoId() + " debe ser mayor a 0");
            }
            Producto producto = productoService.obtenerProductoPorId(item.productoId())
                    .orElseThrow(() -> new RecursoNoEncontradoException(
                            "No existe el producto con id " + item.productoId()));

            productos.put(producto.getId(), producto);
            cantidadTotalPorProducto.merge(producto.getId(), item.cantidad(), Integer::sum);
        }

        for (Map.Entry<Long, Integer> entrada : cantidadTotalPorProducto.entrySet()) {
            Producto producto = productos.get(entrada.getKey());
            int pedida = entrada.getValue();
            int disponible = producto.getStock();
            if (pedida > disponible) {
                throw new StockInsuficienteException("Stock insuficiente para " + producto.getNombre()
                        + ": pedido " + pedida + ", disponible " + disponible);
            }
        }

        // ---------- Fase 2: aplicar ----------
        Pedido pedido = new Pedido();
        pedido.setUsuario(usuario);
        pedido.setFecha(LocalDateTime.now());
        pedido.setEstado(EstadoPedido.PENDIENTE);

        for (ItemPedidoRequest item : request.itemsPedido()) {
            Producto producto = productos.get(item.productoId());
            pedido.agregarLinea(new LineaPedido(producto, item.cantidad()));
        }

        // Descontar stock. No hace falta llamar a save() del producto: dentro de una
        // transacción, Hibernate detecta el cambio (dirty checking) y hace el UPDATE solo.
        for (Map.Entry<Long, Integer> entrada : cantidadTotalPorProducto.entrySet()) {
            Producto producto = productos.get(entrada.getKey());
            producto.setStock(producto.getStock() - entrada.getValue());
        }

        // cascade = ALL: al guardar el pedido se guardan también sus líneas
        return pedidoRepository.save(pedido);
    }

    @Override
    @Transactional
    public Pedido cambiarEstado(Long id, EstadoPedido estado) {
        if (estado == null) {
            throw new IllegalArgumentException("Debe indicar el estado nuevo");
        }
        Pedido pedido = pedidoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el pedido con id " + id));
        pedido.setEstado(estado);
        return pedidoRepository.save(pedido);
    }
}
