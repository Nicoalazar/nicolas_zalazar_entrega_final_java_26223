package com.techlab.excepciones;

/**
 * Se lanza cuando un pedido pide más unidades de las que hay en stock.
 * Extiende RuntimeException (unchecked) para que @Transactional haga rollback automáticamente.
 */
public class StockInsuficienteException extends RuntimeException {

    public StockInsuficienteException(String mensaje) {
        super(mensaje);
    }
}
