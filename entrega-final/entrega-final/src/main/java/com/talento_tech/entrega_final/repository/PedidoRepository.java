package com.talento_tech.entrega_final.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.talento_tech.entrega_final.model.Pedido;

public interface PedidoRepository extends JpaRepository<Pedido, Integer> {

}