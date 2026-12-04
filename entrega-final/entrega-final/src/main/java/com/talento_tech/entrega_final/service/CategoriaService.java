package com.talento_tech.entrega_final.service;

import java.util.List;
import org.springframework.stereotype.Service;

import com.talento_tech.entrega_final.model.Categoria;
import com.talento_tech.entrega_final.repository.CategoriaRepository;


@Service 
public class CategoriaService {
    
    private final CategoriaRepository categoriaRepository;

    public CategoriaService(CategoriaRepository categoriaRepository) {
        this.categoriaRepository = categoriaRepository;
    }

    // GET /categorias
    public List<Categoria> listarCategorias() {
        return categoriaRepository.findAll();
    }
    
}
