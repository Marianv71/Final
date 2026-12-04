package com.talento_tech.entrega_final.exception;

// Un producto que figura en un pedido no se puede eliminar. Se lanza cuando se intenta eliminar un producto que figura en algún pedido.
public class PlatoEnUsoException extends RuntimeException {

    public PlatoEnUsoException(String mensaje) {
        super(mensaje);
    }
}