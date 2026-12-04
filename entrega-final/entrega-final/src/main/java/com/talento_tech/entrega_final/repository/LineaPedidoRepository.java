package com.talento_tech.entrega_final.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.talento_tech.entrega_final.model.LineaPedido;;

public interface LineaPedidoRepository extends JpaRepository<LineaPedido, Integer> {

    // Líneas de un pedido: recorre la relación LineaPedido -> pedido -> id
    List<LineaPedido> findByPedidoId(int pedidoId);

    // Búsqueda por ID de plato: recorre la relación LineaPedido -> Plato -> id
    boolean existsByPlatoId(int platoId);

}