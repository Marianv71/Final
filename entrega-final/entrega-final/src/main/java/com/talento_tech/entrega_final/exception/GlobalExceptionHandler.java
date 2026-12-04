package com.talento_tech.entrega_final.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice  // => Marca la clase como asesora de todos los controladores, para manejar excepciones de manera global
public class GlobalExceptionHandler {
    
    @ExceptionHandler (PlatoNoEncontrado.class) // => Maneja la excepción PlatoNoEncontrado
    public ResponseEntity<String> manejarPlatoNoEncontrado(PlatoNoEncontrado ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ex.getMessage()); // => Devuelve el mensaje de la excepción Error 404 Not Found
    }

    @ExceptionHandler (PlatoSinStock.class) // => Maneja la excepción PlatoSinStock
    public ResponseEntity<String> manejarPlatoSinStock(PlatoSinStock ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage()); // => Devuelve el mensaje de la excepción Error 400 Bad Request
    }

    @ExceptionHandler (PlatoDuplicadoException.class) // => Maneja la excepción PlatoDuplicadoException
    public ResponseEntity<String> manejarPlatoDuplicado(PlatoDuplicadoException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(ex.getMessage()); // => Devuelve el mensaje de la excepción Error 400 Bad Request
    }

    // PedidoNoEncontradoException (lanzada por PedidoService.obtenerPorId) => 404 Not Found: el pedido que se pidió no existe.
    @ExceptionHandler(PedidoNoEncontradoException.class)
    public ResponseEntity<String> manejarPedidoNoEncontrado(PedidoNoEncontradoException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());     // 404
    }

    // El plato figura en algún pedido y no se puede eliminar => 409 Conflict
    @ExceptionHandler(PlatoEnUsoException.class)
    public ResponseEntity<String> manejarPlatoEnUso(PlatoEnUsoException e) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());      // 409
    }

    // Datos inválidos (nombre vacío, categoría inexistente, cantidad cero, etc.) => 400 Bad Request
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> manejarDatosInvalidos(IllegalArgumentException e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());   // 400
    }

}   
