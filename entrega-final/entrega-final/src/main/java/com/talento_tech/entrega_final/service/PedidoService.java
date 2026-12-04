package com.talento_tech.entrega_final.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.talento_tech.entrega_final.dto.ItemPedidoRequest;
import com.talento_tech.entrega_final.dto.LineaPedidoResponse;
import com.talento_tech.entrega_final.dto.PedidoRequest;
import com.talento_tech.entrega_final.dto.PedidoResponse;
import com.talento_tech.entrega_final.exception.PedidoNoEncontradoException;
import com.talento_tech.entrega_final.exception.PlatoSinStock;
import com.talento_tech.entrega_final.model.LineaPedido;
import com.talento_tech.entrega_final.model.Pedido;
import com.talento_tech.entrega_final.model.Platos;
import com.talento_tech.entrega_final.repository.LineaPedidoRepository;
import com.talento_tech.entrega_final.repository.PedidoRepository;


@Service
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final LineaPedidoRepository lineaPedidoRepository;
    private final PlatoService platoService;

    public PedidoService(PedidoRepository pedidoRepository,
            LineaPedidoRepository lineaPedidoRepository,
            PlatoService platoService) {
        this.pedidoRepository = pedidoRepository;
        this.lineaPedidoRepository = lineaPedidoRepository;
        this.platoService = platoService;
    }

    // ------------------------------------------------------------------------
    // POST /pedidos
    // Se trabaja en dos pasos para no dejar un pedido a medias:
    // 1) se validan TODAS las líneas (sin tocar la base);
    // 2) recién cuando todo es válido se guarda el pedido y se descuenta el stock.
    // Si una línea falla en el paso 1, no se modificó nada.
    // ------------------------------------------------------------------------
    public PedidoResponse crear(PedidoRequest request) {
        if (request.getItems() == null || request.getItems().isEmpty()) {
            throw new IllegalArgumentException("El pedido debe tener al menos un Plato.");
        }

        // ----- Paso 1: validar -----
        List<Platos> platos = new ArrayList<>();
        List<Integer> idsVistos = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;

        for (ItemPedidoRequest item : request.getItems()) {
            if (item.getCantidad() <= 0) {
                throw new IllegalArgumentException("La cantidad debe ser mayor a cero.");
            }
            if (idsVistos.contains(item.getPlatoId())) {
                throw new IllegalArgumentException(
                        "El Plato " + item.getPlatoId() + " está repetido en el pedido.");
            }
            idsVistos.add(item.getPlatoId());

            // Si el plato no existe, obtenerPorId lanza la excepción (404)
            Platos p = platoService.obtenerPorId(item.getPlatoId());

            if (p.getStock() < item.getCantidad()) {
                throw new PlatoSinStock("Stock insuficiente para " + p.getNombre()
                        + ": disponible " + p.getStock() + ", pedido " + item.getCantidad() + ".");
            }

            platos.add(p);
            // precio x cantidad, con BigDecimal
            total = total.add(p.getPrecio().multiply(BigDecimal.valueOf(item.getCantidad())));
        }

        // ----- Paso 2: guardar -----
        Pedido pedido = new Pedido();
        pedido.setFecha(LocalDateTime.now());
        pedido.setTotal(total);
        pedido = pedidoRepository.save(pedido);

        List<LineaPedido> lineas = new ArrayList<>();
        for (int i = 0; i < platos.size(); i++) {
            Platos p = platos.get(i);
            int cantidad = request.getItems().get(i).getCantidad();

            LineaPedido linea = new LineaPedido();
            linea.setPedido(pedido);
            linea.setPlato(p);
            linea.setCantidad(cantidad);
            linea.setPrecioUnitario(p.getPrecio());
            lineas.add(lineaPedidoRepository.save(linea));

            platoService.descontarStock(p, cantidad);
        }

        return armarRespuesta(pedido, lineas);
    }

    // GET /pedidos
    public List<PedidoResponse> listarTodos() {
        List<PedidoResponse> respuesta = new ArrayList<>();
        for (Pedido pedido : pedidoRepository.findAll()) {
            List<LineaPedido> lineas = lineaPedidoRepository.findByPedidoId(pedido.getId());
            respuesta.add(armarRespuesta(pedido, lineas));
        }
        return respuesta;
    }

    // GET /pedidos/{id}
    public PedidoResponse obtenerPorId(int id) {
        Optional<Pedido> resultado = pedidoRepository.findById(id);
        if (resultado.isEmpty()) {
            throw new PedidoNoEncontradoException("No se encontro un pedido con el id " + id);
        }
        Pedido pedido = resultado.get();
        return armarRespuesta(pedido, lineaPedidoRepository.findByPedidoId(id));
    }

    // Convierte el pedido y sus líneas (entidades) en el DTO que se devuelve
    private PedidoResponse armarRespuesta(Pedido pedido, List<LineaPedido> lineas) {
        List<LineaPedidoResponse> detalle = new ArrayList<>();
        for (LineaPedido l : lineas) {
            BigDecimal subtotal = l.getPrecioUnitario().multiply(BigDecimal.valueOf(l.getCantidad()));
            detalle.add(new LineaPedidoResponse(
                    l.getPlato().getId(),
                    l.getPlato().getNombre(),
                    l.getCantidad(),
                    l.getPrecioUnitario(),
                    subtotal));
        }
        return new PedidoResponse(pedido.getId(), pedido.getFecha(), pedido.getTotal(), detalle);
    }
}