package com.talento_tech.entrega_final.model;

import java.math.BigDecimal;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

/*
 * Modelo de dominio: representa un producto del Menú del restaurante.
 *
 * Aplica encapsulamiento: los atributos son privados y se accede
 * a ellos a través de getters y setters. Esta clase no sabe nada
 * sobre cómo se guardan los Platos ni cómo se muestran al cliente;
 * su única responsabilidad es representar un Plato.
 */

@Entity // Indica que la clase se correspone con una tabla de la base de datos. La clase se tiene que llamar igual que la tabla, y los atributos igual que las columnas.
public class Platos {
/*  
    Atributos privados: nadie de afuera puede modificarlos directamente.
    Para acceder o modificarlos se usan los métodos getters y setters definidos más abajo.
 */

    @Id // Indica que el atributo es la clave primaria de la tabla
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Indica que el valor se genera automáticamente
    private int id;
    private String nombre;
    private BigDecimal precio;
    private int stock;
    
    //@Transient // Indica que este atributo no se guarda en la base de datos
    @ManyToOne 
    @JoinColumn(name = "id_categoria") // Indica que la columna id_categoria es la clave foránea que referencia a la tabla Categoria
    private Categoria categoria;

    /*  Constructor sin ID: el ID lo asigna el PlatoService al
        momento de guardarlo. El usuario nunca elige el ID.
    */
    public Platos(String nombre, BigDecimal precio, int stock, Categoria categoria) {
        this.nombre = nombre;
        this.precio = precio;
        this.stock = stock;
        this.categoria = categoria;
    }

    /* 
       Constructor vacío: útil para crear un Plato y completarlo con setters después.
       También lo necesitará Spring/JPA más adelante en el curso. 
    */

    public Platos() {
    }

    /* Getters y Setters: la única forma de acceder o modificar
       los atributos privados desde afuera de la clase. 
    */

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public BigDecimal getPrecio() {
        return precio;
    }

    public void setPrecio(BigDecimal precio) {
        this.precio = precio;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public void setCategoria(Categoria categoria) {
        this.categoria = categoria;
    }

    // toString() sobreescribe el método heredado de Object.
    // Sirve para mostrar el Plato de forma legible al listarlo
    // en consola. Cuando hagamos System.out.println(Plato), Java
    // llama automáticamente a este método.
    @Override
    public String toString() {
        String nombreCategoria = (categoria != null) ? categoria.getNombre() : "Sin categoría";
        return "ID: " + id +
                " | " + nombre +
                " | $ " + precio +
                " | Stock: " + stock +
                " | Categoría: " + nombreCategoria;
    }

    public void mostrar() {
        System.out.println(this);
    }    
    
}
