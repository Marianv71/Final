package com.talento_tech.entrega_final.repository;

import com.talento_tech.entrega_final.model.Categoria;

import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoriaRepository extends JpaRepository<Categoria, Integer> {
    //JPA nos permite hacer operaciones CRUD sin necesidad de escribir código SQL.
    // findById(id) ya viene heredado de JpaRepository y devuelve un Optional<Categoria>.
}
