package com.talento_tech.entrega_final.dto;

import java.math.BigDecimal;

public class PlatoConCategoria {

    private int id;
    private String nombre; 
    private BigDecimal precio;
    private int stock;
    private String categoria;


    public PlatoConCategoria(int id, String nombre, BigDecimal precio, int stock, String categoria) {
        this.id = id;
        this.nombre = nombre;
        this.precio = precio;
        this.stock = stock;
        this.categoria = categoria;        
    }
    
    public int getId() {
        return id;
    }

    public String getNombrePlato() {
        return nombre;
    }

    public BigDecimal getPrecio() {
        return precio;
    }

    public int getStock() {
        return stock;
    }

    public String getCategoria() {
        return categoria;
    }
    
}
