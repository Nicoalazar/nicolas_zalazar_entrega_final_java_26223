package com.techlab.pedidos;

import com.techlab.usuarios.Usuario;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "pedido")
public class Pedido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    private LocalDateTime fecha;

    // STRING guarda el nombre ("PENDIENTE") y no la posición (0, 1, 2...)
    @Enumerated(EnumType.STRING)
    private EstadoPedido estado;

    // Relación unidireccional: el pedido conoce sus líneas, la línea no conoce su pedido.
    // La columna pedido_id se crea en la tabla linea_pedido.
    // cascade = ALL: al guardar el pedido se guardan sus líneas.
    @OneToMany(cascade = CascadeType.ALL)
    @JoinColumn(name = "pedido_id")
    private List<LineaPedido> lineas = new ArrayList<>();

    public Pedido() {
    }

    public void agregarLinea(LineaPedido linea) {
        lineas.add(linea);
    }

    // Como empieza con "get", Spring lo incluye en el JSON como "total"
    public Double getTotal() {
        double total = 0;
        for (LineaPedido linea : lineas) {
            total += linea.getSubtotal();
        }
        return total;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public void setFecha(LocalDateTime fecha) {
        this.fecha = fecha;
    }

    public EstadoPedido getEstado() {
        return estado;
    }

    public void setEstado(EstadoPedido estado) {
        this.estado = estado;
    }

    public List<LineaPedido> getLineas() {
        return lineas;
    }

    public void setLineas(List<LineaPedido> lineas) {
        this.lineas = lineas;
    }
}
