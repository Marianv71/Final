package com.talento_tech.entrega_final.util;

import java.math.BigDecimal;

import com.talento_tech.entrega_final.exception.PlatoSinStock;

/*
    Clase con métodos de validación reutilizables.
    Todos los metodos son estáticos: no necesitamos crear una instancia de Validador para usarlos.
    Se invocan directamente.
*/

public class Validador {
    /* 
        Validaciones de datos de los Platos
        Estos métodos lanzan una excepción si los datos son inválidos
        No retornan nada: si terminan sin lanzar la excepción, el dato es válido. 
    */

    public static void validarNombre(String nombre){
        // Un nombre nulo o vacío no representa un Plato válido
        if (nombre == null || nombre.trim().isEmpty()){
            throw new IllegalArgumentException("El nombre del Plato no puede estar vacío.");
        }
    }

    public static void validarPrecio(BigDecimal precio){ //BigDecimal es una clase, no un tipo primitivo, asique puede ser nulo y no admite operadores de comparación como < o >. Por eso usamos compareTo
        // Que No sean negativos                  
       if (precio == null) {
            throw new IllegalArgumentException("El precio del plato es obligatorio.");
        }

        if ( precio.compareTo(BigDecimal.ZERO) < 0){
            throw new IllegalArgumentException("El precio del plato no puede ser negativo.");
        }
    }

    public static void validarStock( int stock){
        /* Stock negativo no es válido.
           Usamos nuestra excepción personalizada 
        */

        if (stock < 0){
            throw new PlatoSinStock("El stock no puede ser negativo.");
        }
    }    
   
}
