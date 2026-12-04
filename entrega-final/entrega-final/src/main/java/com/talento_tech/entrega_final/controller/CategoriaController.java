package com.talento_tech.entrega_final.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.talento_tech.entrega_final.model.Categoria;
import com.talento_tech.entrega_final.service.CategoriaService;

@RestController 
@RequestMapping ("/categorias") // Endpoint de la ruta - // Endpoint base para todos los métodos de este controlador - Prefijo común para todas las rutas de este controlador
//@CrossOrigin (origins = "http://localhost:5500") // Permite solicitudes desde el frontend de Visual


public class CategoriaController {

    private final CategoriaService categoriaService;
    
    public CategoriaController(CategoriaService categoriaService) {
        this.categoriaService = categoriaService;
    }

    // GET /categorias
    @GetMapping 
    public ResponseEntity<List<Categoria>> listarCategorias() {
        return ResponseEntity.ok(categoriaService.listarCategorias()); // Devuelve la lista de categorías, si no hay, devuelve [] 200
    }


    

}
