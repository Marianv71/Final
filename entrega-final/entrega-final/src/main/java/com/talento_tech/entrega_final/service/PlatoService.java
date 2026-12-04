package com.talento_tech.entrega_final.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.talento_tech.entrega_final.dto.PlatoConCategoria;
import com.talento_tech.entrega_final.exception.PlatoDuplicadoException;
import com.talento_tech.entrega_final.exception.PlatoEnUsoException;
import com.talento_tech.entrega_final.exception.PlatoNoEncontrado;
import com.talento_tech.entrega_final.model.Categoria;
import com.talento_tech.entrega_final.model.Platos;
import com.talento_tech.entrega_final.repository.CategoriaRepository;
import com.talento_tech.entrega_final.repository.LineaPedidoRepository;
import com.talento_tech.entrega_final.repository.PlatoRepository;
import com.talento_tech.entrega_final.util.Validador;


/* Capa de Servicio: contiene la lógica del negocio de nuestro sistema
    Es responsable de:
        - Mantener la coleccion de platos
        - Asignar el ID al guardar un nuevo plato
        - Validar los datos antes de guardar o actualizar
        - Buscar, modificar y eliminar platos por ID

    No tiene Scanner ni System.out : no interuactúa con el usuario.
    Quien quiera mostrar mensajes o leer datos lo hace por afuera ( lo hace la clase main )

    ******    
    SPOILER: esta separación nos va a permitir en clases siguientes , reemplazar el menu por una API REST sin tocar este archivo
    ******
*/

@Service 
public class PlatoService {

    
    // -------------------------------------------- //
    private final PlatoRepository repository;
    public final LineaPedidoRepository lineaPedidoRepository;

    private final CategoriaRepository categoriaRepository;

    public PlatoService(PlatoRepository repository, LineaPedidoRepository lineaPedidoRepository, CategoriaRepository categoriaRepository) { // => Inyección de dependencias: Spring nos da una instancia de cada repositorio para poder usarla - Inyección por constructor
        this.categoriaRepository = categoriaRepository;
        this.repository = repository;
        this.lineaPedidoRepository = lineaPedidoRepository;
    }

    // -------------------------------------------- //

    // OPERACIONES CRUD ( Create, Read, Update, Delete )

    // CREATE :  agregar un nuevo plato
    // POST /platos
    public Platos guardar (Platos p) {
        /* Validamos antes de guardar. Si algo esta mal, se lanza la 
           excepción y el plato NO se agrega a la lista 
        */

        Validador.validarNombre(p.getNombre());
        Validador.validarPrecio(p.getPrecio());
        Validador.validarStock(p.getStock());
        
        if (repository.existsByNombreIgnoreCase(p.getNombre())) {
            throw new PlatoDuplicadoException("Ya existe un Plato con el nombre: " + p.getNombre());
        }

        //El ID lo asigna la BD no el usuario. 
        p.setId(0);
        p.setCategoria(obtenerCategoria(p));
        
        validarPlatoDuplicado(p); // => Validamos que no exista un plato con el mismo nombre

        // Guardo el plato
        return repository.save(p); // => Guarda el plato en la base de datos y devuelve el plato guardado con el ID asignado por la BD
    }

    // READ: devuelve toda la lista de Platos
       public List<Platos> listarTodos(){
        return repository.findAll(); // => Devuelve todos los platos de la base de datos. Select * from plato
    }

    // Buscar un Plato por ID
    public Platos obtenerPorId(int id) {
        for(Platos p : repository.findAll()){
            if(p.getId() == id){
                return p;
            }
        }
        throw new PlatoNoEncontrado("No se encontró un plato con el ID " + id);
    }

    // READ: devuelve todos los platos de una categoría
    // GET /platos/categoria/{categoria}
    public List<Platos> listarPorCategoria(String categoria) {
        
        /*  Todo este bloque de código se reemplaza por la consulta JPA que está abajo
        --------------------------------------------------------------------
        List<Platos> platosPorCategoria = new ArrayList<>();
        for (Platos p : repository.findAll()) {
            if (p.getCategoria().getNombre().equalsIgnoreCase(categoria)) {
                platosPorCategoria.add(p);
            }
        }
        return platosPorCategoria; 
        --------------------------------------------------------------------        
        */

        return repository.findByCategoriaNombreIgnoreCase(categoria);
    }

    // BUSCAR por un Plato por Nombre
    // Get /platos?nombre={nombre}
    public List<Platos> buscarPorNombre(String nombre) {
        return repository.findByNombreContainingIgnoreCase(nombre);
    }


    //Comprueba que la Categoría enviada exista en la base y la devuelve completa
    private Categoria obtenerCategoria(Platos p) {
        // Aquí se implementa la lógica para buscar la categoría en la base de datos
        // y devolver la categoría completa. Por ahora, simplemente devolvemos la categoría del plato.
        if (p.getCategoria() == null) {
            throw new IllegalArgumentException("La categoría del plato no puede ser nula. Es obligatoria");
        }
        int idCategoria = p.getCategoria().getId();
        Optional<Categoria> resultadoCategoria = categoriaRepository.findById(idCategoria);
        if (resultadoCategoria.isEmpty()) {            
            throw new IllegalArgumentException("La categoría con ID " + idCategoria + " no existe.");
        }
        return resultadoCategoria.get();
    }
    

    // UPDATE: actualiza los datos de un plato existente
    // PUT /platos/{id}
    public Platos actualizar(int id,Platos datos){
        // Reutilizamos obtenerPorId . Si lanza excepción la actualización se cancela
        Platos p = obtenerPorId(id);

        //Validamos los datos antes de aplicarlos
        Validador.validarNombre(datos.getNombre());
        Validador.validarPrecio(datos.getPrecio());
        Validador.validarStock(datos.getStock());
        
        if(repository.existsByNombreIgnoreCaseAndIdNot(datos.getNombre(), id)) {
            throw new PlatoDuplicadoException("Ya existe un Plato con el nombre: " + datos.getNombre());
        }

        // Modificamos el plato encontrado y lo guardamos en la base de datos
        p.setNombre(datos.getNombre());
        p.setPrecio(datos.getPrecio());
        p.setStock(datos.getStock());
        p.setCategoria(obtenerCategoria(datos)); // Comprueba que la categoría exista

        return repository.save(p);
    }

    // DELETE: eliminar un plato por ID => DELETE /platos/{id}
    public void eliminar(int id){ // Se busca el Plato por ID. Si no existe, se lanza la excepción (404)
        Platos p = obtenerPorId(id);

        // Antes de eliminar, verificamos si el plato está en uso en algún pedido
        if(lineaPedidoRepository.existsByPlatoId(id)) {
            throw new PlatoEnUsoException("No se puede eliminar el plato con ID " + id + " porque figura en algún pedido.");
        }
        repository.delete(p);
    }    

    
    private void validarPlatoDuplicado(Platos plato) {
        for (Platos p : repository.findAll()) {
            if (p.getNombre().equalsIgnoreCase(plato.getNombre())) { // => equalsIgnoreCase compara cadenas ignorando mayúsculas y minúsculas
                throw new PlatoDuplicadoException("Ya existe un Plato con el nombre: " + plato.getNombre());
            }
        }
    }

    // GET /platos/valor-total-stock
    // Control de Stock: calcula el valor total del stock de todos los platos
    public BigDecimal calcularValorTotalStock() {
        BigDecimal valorTotal = repository.calcularValorTotalStock();
        if (valorTotal == null) {
            return BigDecimal.ZERO; // Si no hay platos, devolvemos 0 en lugar de null
        }   
        return valorTotal;
    }

    public List<PlatoConCategoria> listarConCategoria() {
        return repository.listarConCategoria();
    }

    //-------------------------------------------- //
    // Lo usa PedidoService: resta las unidades vendidas y guarda el plato.
    // El stock ya se validó antes, por eso aquí no se vuelve a comprobar.
    public void descontarStock(Platos p, int cantidad) {
        p.setStock(p.getStock() - cantidad);
        repository.save(p);
    }


}
