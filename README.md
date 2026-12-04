C26224-Java-Entrega_Final - Villavicencio; Mariana

# Restaurante "Como en Casa" - Proyecto Final

API REST en Java con Spring Boot y MySQL para gestionar los Platos del menú de un Restaurante y sus pedidos, con un frontend en HTML, CSS y JavaScript.

Entrega final del curso Back-End Java - Talento Tech 2026.

## Tecnologías

- Java 25
- Spring Boot 4.2.0 (Web MVC y Data JPA)
- MySQL (conector `mysql-connector-j`)
- Maven (incluye Maven Wrapper)
- HTML, CSS y JavaScript con `fetch`

## Estructura del proyecto

```
entrega-final/
├── front/                          Frontend
│   ├── index.html
│   ├── script.js
│   └── style.css
├── src/main/java/com/talento_tech/entrega_final/
│   ├── EntregaFinalApplication.java    Clase principal
│   ├── config/
│   │   └── CorsConfig.java             Permite las peticiones del frontend
│   ├── controller/                     Endpoints REST
│   │   ├── CategoriaController.java
│   │   ├── PedidoController.java
│   │   └── PlatoController.java
│   ├── service/                        Lógica de negocio
│   │   ├── CategoriaService.java
│   │   ├── PedidoService.java
│   │   └── PlatoService.java
│   ├── repository/                     Acceso a datos (JpaRepository)
│   │   ├── CategoriaRepository.java
│   │   ├── LineaPedidoRepository.java
│   │   ├── PedidoRepository.java
│   │   └── PlatoRepository.java
│   ├── model/                          Entidades JPA
│   │   ├── Categoria.java
│   │   ├── LineaPedido.java
│   │   ├── Pedido.java
│   │   └── Platos.java
│   ├── dto/                            Objetos de entrada y salida de la API
│   │   ├── ItemPedidoRequest.java
│   │   ├── LineaPedidoResponse.java
│   │   ├── PedidoRequest.java
│   │   ├── PedidoResponse.java
│   │   └── PlatoConCategoria.java
│   ├── exception/                      Excepciones propias y manejador global
│   │   ├── GlobalExceptionHandler.java
│   │   ├── PedidoNoEncontradoException.java
│   │   ├── PlatoDuplicadoException.java
│   │   ├── PlatoEnUsoException.java
│   │   ├── PlatoNoEncontrado.java
│   │   └── PlatoSinStock.java
│   └── util/
│       └── Validador.java              Validaciones de los platos
├── src/main/resources/
│   └── application.properties
├── src/test/java/                      Prueba de carga del contexto
├── mvnw / mvnw.cmd
└── pom.xml
```

El flujo de una petición es: **Controller → Service → Repository → MySQL**.

## Configuración de la base de datos
## Script SQL

```sql
CREATE DATABASE IF NOT EXISTS restaurant
  CHARACTER SET utf8mb4;

USE restaurant;

CREATE TABLE categoria (
    id     INT          NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(255) NOT NULL,
    PRIMARY KEY (id)
);

//Las categorías son Delivery, Salón y Menú

CREATE TABLE platos (
    id           INT           NOT NULL AUTO_INCREMENT,
    nombre       VARCHAR(255)  NOT NULL,
    precio       DECIMAL(10,2) NOT NULL,
    stock        INT           NOT NULL DEFAULT 0,
    id_categoria INT           NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_platos_categoria
        FOREIGN KEY (id_categoria) REFERENCES categoria (id)
);

CREATE TABLE pedido (
    id    INT           NOT NULL AUTO_INCREMENT,
    fecha DATETIME(6)   NOT NULL,
    total DECIMAL(12,2) NOT NULL,
    PRIMARY KEY (id)
);

CREATE TABLE linea_pedido (
    id              INT           NOT NULL AUTO_INCREMENT,
    pedido_id       INT           NOT NULL,
    plato_id        INT           NOT NULL,
    cantidad        INT           NOT NULL,
    precio_unitario DECIMAL(10,2) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_linea_pedido
        FOREIGN KEY (pedido_id) REFERENCES pedido (id),
    CONSTRAINT fk_linea_plato
        FOREIGN KEY (plato_id) REFERENCES platos (id)
);
```
