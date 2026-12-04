package com.talento_tech.entrega_final.controller;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestBody;

import com.talento_tech.entrega_final.dto.PlatoConCategoria;
import com.talento_tech.entrega_final.model.Platos;
import com.talento_tech.entrega_final.service.PlatoService;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

// Producto Controller va a ser el que nos comunique con el Frontend
// Va a tener los Endpoints, suplanta al Main

@RestController 
@RequestMapping ("/platos") // Endpoint de la ruta - // Endpoint base para todos los métodos de este controlador - Prefijo común para todas las rutas de este controlador
//@CrossOrigin (origins = "http://localhost:5500") // Permite solicitudes desde el frontend de Visual


public class PlatoController {
    
    private final PlatoService platoService;

    // Inyección por constructor. Con un único constructor, @Autowired es opcional
    // El PDF lo muestra con @Autowired; ambas versiones funciona
    public PlatoController(PlatoService platoService) {
        this.platoService = platoService;
    }

    // 1º GET para obtener los platos /platos => devuelve la lista completa de platos
    @GetMapping // Endpoint para obtener todos los platos
    public ResponseEntity<List<Platos>> listarTodos() { 
        // ResponseEntity nos permite devolver un código de estado HTTP junto con el objeto Plato - LOS QUE SALEN BIEN
        return ResponseEntity.ok(platoService.listarTodos());
    }

    @GetMapping("/categoria/{categoria}")
    public ResponseEntity<List<Platos>> getPlatosPorCategoria(@PathVariable String categoria) {
        // Implementar lógica para obtener platos por categoría
        return ResponseEntity.ok(platoService.listarPorCategoria(categoria)); //=> 200 OK + la lista de platos de esa categoría
    }

    @GetMapping("/{id}")
    public ResponseEntity<Platos> getPlato(@PathVariable int id) {
        return ResponseEntity.ok(platoService.obtenerPorId(id)); // => Devuelve 200 OK + el plato con ese ID
    }
    
    @GetMapping(params = "nombre")
    public ResponseEntity<List<Platos>> buscarPorNombre(@RequestParam String nombre) { // @RequestParam nos permite obtener el valor del parámetro de consulta "nombre" de la URL, después del signo ?
        return ResponseEntity.ok(platoService.buscarPorNombre(nombre));
    }
    

    // POST /platos => @RequestBody convierte el JSON del cuerpo en un Plato
    @PostMapping
    public ResponseEntity<Platos> crear(@RequestBody Platos plato) { //El cuerpo de la consulta, es el plato que va a recibir                    
        Platos nuevo = platoService.guardar(plato); // Llamamos al servicio para guardar el plato
        //return ResponseEntity.status(201).body(nuevo);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevo); // => Devuelve 201 OK + el plato con ese ID
    }
     
    // PUT /platos => @RequestBody convierte el JSON del cuerpo en un Plato
    @PutMapping("/{id}")
    public ResponseEntity<Platos> actualizar(@PathVariable int id, @RequestBody Platos plato) {
        return ResponseEntity.ok(platoService.actualizar(id, plato));
    }
    
    // DELETE /platos => RequestBody convierte el JSON del cuerpo en un Plato
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable int id) {
        platoService.eliminar(id);
        return ResponseEntity.noContent().build(); // => Devuelve 204 OK 
    } 

    @GetMapping("valor-stock")
    public ResponseEntity<BigDecimal> getValorTotalStock() {        
        return ResponseEntity.ok(platoService.calcularValorTotalStock());
    }
    
    @GetMapping("/lista-ConCategoria")
    public ResponseEntity<List<PlatoConCategoria>> listarConCategoria() {
        return ResponseEntity.ok(platoService.listarConCategoria());
    }
    

}
