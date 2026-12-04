package com.talento_tech.entrega_final.dto;

import java.util.List;

// Cuerpo del POST /pedidos: { "items": [ { "platoId": 1, "cantidad": 2 }, ... ] }
public class PedidoRequest {

    private List<ItemPedidoRequest> items;

    public PedidoRequest() {
    }

    public List<ItemPedidoRequest> getItems() {
        return items;
    }

    public void setItems(List<ItemPedidoRequest> items) {
        this.items = items;
    }
    
}