# Restaurante "Como en Casa" - Proyecto Final

API REST en Java con Spring Boot y MySQL para gestionar los platos del menú de un restaurante y sus pedidos, con un frontend en HTML, CSS y JavaScript.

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

Archivo `src/main/resources/application.properties`:

```properties
spring.application.name=entrega-final
spring.datasource.url=jdbc:mysql://localhost:3306/restaurant
spring.datasource.username=root
spring.datasource.password=
spring.jpa.hibernate.ddl-auto=validate
spring.jpa.show-sql=true
```

- Base de datos `restaurant` en `localhost:3306`.
- Usuario `root` sin contraseña. Si su instalación usa otra, cambie `username` y `password`.
- `ddl-auto=validate`: Hibernate **no crea las tablas**, solo verifica que coincidan con las entidades. Hay que ejecutar el script SQL antes de iniciar la aplicación.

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

### Datos de ejemplo

Las categorías se cargan por SQL, porque la API solo permite listarlas.

```sql
INSERT INTO categoria (nombre) VALUES
    ('Entradas'), ('Platos principales'), ('Postres'), ('Bebidas');

INSERT INTO platos (nombre, precio, stock, id_categoria) VALUES
    ('Empanadas de carne', 1500.00, 50, 1),
    ('Milanesa con papas', 8500.00, 20, 2),
    ('Flan con dulce de leche', 3200.00, 15, 3),
    ('Agua mineral', 1200.00, 40, 4);
```

### Relaciones

- Una **categoría** tiene muchos **platos**.
- Un **pedido** tiene muchas **líneas de pedido**.
- Cada **línea de pedido** apunta a un **plato** y guarda el precio del momento de la compra.

## Cómo ejecutar el proyecto

1. Tener instalados JDK 25 y MySQL, con el servicio de MySQL iniciado.
2. Ejecutar el script SQL.
3. Desde la carpeta del proyecto, iniciar la API:

   ```bash
   # Windows
   mvnw.cmd spring-boot:run

   # Linux / macOS
   ./mvnw spring-boot:run
   ```

   La API queda disponible en `http://localhost:8080`.

4. Abrir `front/index.html` con **Live Server** de Visual Studio Code (puerto 5500). CORS solo permite `http://localhost:5500` y `http://127.0.0.1:5500`.

## Endpoints

### Categorías

| Método | URL | Descripción | Respuesta |
|--------|-----|-------------|-----------|
| GET | `/categorias` | Lista las categorías | 200 |

### Platos

| Método | URL | Descripción | Respuesta |
|--------|-----|-------------|-----------|
| GET | `/platos` | Lista todos los platos | 200 |
| GET | `/platos/{id}` | Obtiene un plato por ID | 200 / 404 |
| GET | `/platos?nombre={texto}` | Busca por nombre (parcial, sin distinguir mayúsculas) | 200 |
| GET | `/platos/categoria/{categoria}` | Platos de una categoría, por nombre | 200 |
| GET | `/platos/lista-ConCategoria` | Platos con el nombre de su categoría | 200 |
| GET | `/platos/valor-stock` | Valor total del stock (suma de precio × stock) | 200 |
| POST | `/platos` | Crea un plato | 201 / 400 / 409 |
| PUT | `/platos/{id}` | Actualiza un plato | 200 / 400 / 404 / 409 |
| DELETE | `/platos/{id}` | Elimina un plato | 204 / 404 / 409 |

Cuerpo de `POST` y `PUT`:

```json
{
  "nombre": "Ravioles de verdura",
  "precio": 7800.00,
  "stock": 10,
  "categoria": { "id": 2 }
}
```

### Pedidos

| Método | URL | Descripción | Respuesta |
|--------|-----|-------------|-----------|
| GET | `/pedidos` | Lista los pedidos con sus líneas | 200 |
| GET | `/pedidos/{id}` | Obtiene un pedido por ID | 200 / 404 |
| POST | `/pedidos` | Crea un pedido y descuenta el stock | 201 / 400 / 404 |

Cuerpo de `POST /pedidos`:

```json
{
  "items": [
    { "platoId": 1, "cantidad": 2 },
    { "platoId": 4, "cantidad": 1 }
  ]
}
```

Respuesta:

```json
{
  "id": 1,
  "fecha": "2026-12-04T20:30:00",
  "total": 4200.00,
  "lineas": [
    { "platoId": 1, "plato": "Empanadas de carne", "cantidad": 2, "precioUnitario": 1500.00, "subtotal": 3000.00 },
    { "platoId": 4, "plato": "Agua mineral", "cantidad": 1, "precioUnitario": 1200.00, "subtotal": 1200.00 }
  ]
}
```

## Reglas de negocio y validaciones

- El nombre del plato es obligatorio y no puede repetirse.
- El precio es obligatorio y no puede ser negativo.
- El stock no puede ser negativo.
- La categoría es obligatoria al crear o actualizar un plato y debe existir.
- Un pedido necesita al menos un plato, con cantidades mayores a cero y sin platos repetidos.
- Se validan todas las líneas antes de guardar el pedido; si falta stock, no se guarda nada.
- No se puede eliminar un plato que figura en algún pedido.

## Manejo de errores

`GlobalExceptionHandler` responde con el mensaje en texto plano:

| Excepción | Código |
|-----------|--------|
| `PlatoNoEncontrado` | 404 Not Found |
| `PedidoNoEncontradoException` | 404 Not Found |
| `PlatoSinStock` | 400 Bad Request |
| `PlatoDuplicadoException` | 409 Conflict |
| `PlatoEnUsoException` | 409 Conflict |
| `IllegalArgumentException` (datos inválidos) | 400 Bad Request |
