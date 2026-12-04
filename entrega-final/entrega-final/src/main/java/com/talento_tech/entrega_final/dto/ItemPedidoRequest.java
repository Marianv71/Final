package com.talento_tech.entrega_final.dto;

// Una línea del pedido tal como la envía el cliente: qué Plato y cuántas unidades.
public class ItemPedidoRequest {

    private int platoId;
    private int cantidad;

    // Constructor vacío y setters: los necesita Jackson para convertir el JSON
    public ItemPedidoRequest() {
    }

    public int getPlatoId() {
        return platoId;
    }

    public void setPlatoId(int platoId) {
        this.platoId = platoId;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }
}