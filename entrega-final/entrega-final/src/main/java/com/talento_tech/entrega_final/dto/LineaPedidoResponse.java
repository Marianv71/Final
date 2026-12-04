package com.talento_tech.entrega_final.dto;

import java.math.BigDecimal;

// Una línea del pedido tal como la devuelve la API.
public class LineaPedidoResponse {

    private int platoId;
    private String plato;
    private int cantidad;
    private BigDecimal precioUnitario;
    private BigDecimal subtotal;

    public LineaPedidoResponse(int platoId, String plato, int cantidad,
            BigDecimal precioUnitario, BigDecimal subtotal) {
        this.platoId = platoId;
        this.plato = plato;
        this.cantidad = cantidad;
        this.precioUnitario = precioUnitario;
        this.subtotal = subtotal;
    }

    public int getPlatoId() {
        return platoId;
    }

    public String getPlato() {
        return plato;
    }

    public int getCantidad() {
        return cantidad;
    }

    public BigDecimal getPrecioUnitario() {
        return precioUnitario;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }
}