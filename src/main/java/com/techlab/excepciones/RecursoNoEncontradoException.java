package com.techlab.excepciones;

/**
 * Se lanza cuando se busca algo por id y no existe (por ejemplo, un producto dentro de un pedido).
 * El manejador global la convierte en un 404.
 */
public class RecursoNoEncontradoException extends RuntimeException {

    public RecursoNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}
