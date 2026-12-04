package com.talento_tech.entrega_final.repository;

import com.talento_tech.entrega_final.dto.PlatoConCategoria;
import com.talento_tech.entrega_final.model.Platos;

import java.math.BigDecimal;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
 

public interface PlatoRepository extends JpaRepository<Platos, Integer> {

    //JPA nos permite hacer operaciones CRUD sin necesidad de escribir código SQL.

    //Agregamos métodos de consulta personalizados. Spring Data JPA generará automáticamente la implementación de estos métodos basándose en el nombre del método y los parámetros.
    List<Platos> findByNombreContainingIgnoreCase(String nombre);

    List<Platos> findByCategoriaNombreIgnoreCase(String categoriaNombre);

    //@QUERY
    @Query("SELECT SUM(p.precio * p.stock) FROM Platos p")
    BigDecimal calcularValorTotalStock();
   
    @Query ("SELECT new com.talento_tech.entrega_final.dto.PlatoConCategoria(p.id, p.nombre, p.precio, p.stock, c.nombre) FROM Platos p JOIN p.categoria c")
    //el new va a crear un nuevo objeto de este tipo (Tabla temporal)
    List<PlatoConCategoria> listarConCategoria();

    // Controlar nombres duplicados de platos, ignorando mayúsculas y minúsculas. Devuelve true si existe un plato con el mismo nombre, false si no existe.
    boolean existsByNombreIgnoreCase(String nombre);

    //Controlar nombres duplicados de platos, ignorando mayúsculas y minúsculas, pero excluyendo un plato específico por su ID. Devuelve true si existe otro plato con el mismo nombre, false si no existe.
    boolean existsByNombreIgnoreCaseAndIdNot(String nombre, int id);


}
    

