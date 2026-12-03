# TechLab API: e-commerce con Spring Boot y MySQL

API REST para la gestión de **productos**, **categorías**, **usuarios** y **pedidos** de un e-commerce, con validación de stock. Incluye el frontend del template de la cursada conectado a la API.

Proyecto realizado como **entrega final** del curso **Back-End Java** de Talento Tech. Es la evolución de la [preentrega de consola](https://github.com/Nicoalazar/techlab-gestion-java): las mismas ideas (services, validación de stock en dos fases, precio histórico) ahora con base de datos y HTTP.

📹 **Video de las pruebas:** _(link de YouTube pendiente)_

## Tecnologías

- Java 17
- Spring Boot 3.5 (Spring Web y Spring Data JPA)
- Hibernate (implementación de JPA)
- MySQL 8
- Maven (incluye el wrapper `mvnw`)
- HTML, CSS, JavaScript y Bootstrap 5 en el frontend
- Postman para las pruebas

## Requisitos

- JDK 17 o superior
- MySQL 8 en funcionamiento
- (Opcional) IntelliJ IDEA y Postman

## Configuración de MySQL

1. Crear la base de datos y un usuario:

   ```sql
   CREATE DATABASE articulos_db;
   CREATE USER 'articulos'@'%' IDENTIFIED BY 'una_contraseña';
   GRANT ALL PRIVILEGES ON articulos_db.* TO 'articulos'@'%';
   ```

2. Copiar `.env.example` como `.env` en la raíz del proyecto y completar los datos de conexión:

   ```properties
   DB_URL=jdbc:mysql://localhost:3306/articulos_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
   DB_USER=articulos
   DB_PASSWORD=una_contraseña
   ```

   El archivo `.env` no se sube al repositorio, así que `application.properties` no tiene contraseñas. También se pueden definir esas tres variables de entorno en lugar de usar el archivo.

Las tablas **se crean solas** al arrancar (`spring.jpa.hibernate.ddl-auto=update`). Si la base está vacía, la app carga datos de prueba: 4 categorías, 9 productos y 2 usuarios (clase `config/DatosIniciales`).

Para empezar de cero, ejecutar [`sql/reset.sql`](sql/reset.sql) (borra las tablas) y reiniciar la app: las tablas se recrean y los datos de prueba se cargan con ids desde 1.

## Ejecución

Desde la raíz del proyecto:

```bash
./mvnw spring-boot:run        # Linux / macOS
mvnw.cmd spring-boot:run      # Windows
```

Desde IntelliJ IDEA, ejecutar `TechlabApplication`.

La app queda disponible en **http://localhost:8080**:

- **Frontend (tienda):** http://localhost:8080
- **API:** http://localhost:8080/api/...

## Endpoints

### Productos

| Método | Ruta | Descripción |
|---|---|---|
| GET | `/api/productos` | Lista todos los productos |
| GET | `/api/productos/{id}` | Obtiene un producto |
| GET | `/api/productos/buscar?nombre=cafe` | Busca por nombre (parcial, sin distinguir mayúsculas) |
| POST | `/api/productos` | Crea un producto |
| PUT | `/api/productos/{id}` | Actualiza un producto |
| DELETE | `/api/productos/{id}` | Elimina un producto |

```json
POST /api/productos
{
  "nombre": "Café Premium",
  "descripcion": "Café colombiano tostado",
  "precio": 12.50,
  "categoriaId": 1,
  "imagenUrl": "http://ejemplo.com/cafe.jpg",
  "stock": 100
}
```

### Categorías

| Método | Ruta | Descripción |
|---|---|---|
| GET | `/api/categorias` | Lista las categorías |
| GET | `/api/categorias/{id}` | Obtiene una categoría |
| POST | `/api/categorias` | Crea una categoría (`{ "nombre": "Bebidas" }`) |
| PUT | `/api/categorias/{id}` | Actualiza una categoría |
| DELETE | `/api/categorias/{id}` | Elimina una categoría (409 si tiene productos) |

### Usuarios

| Método | Ruta | Descripción |
|---|---|---|
| GET | `/api/usuarios` | Lista los usuarios |
| GET | `/api/usuarios/{id}` | Obtiene un usuario |
| POST | `/api/usuarios` | Crea un usuario (`{ "nombre": "Ana", "email": "ana@mail.com" }`) |
| PUT | `/api/usuarios/{id}` | Actualiza un usuario |
| DELETE | `/api/usuarios/{id}` | Elimina un usuario |
| GET | `/api/usuarios/{id}/pedidos` | Historial de pedidos del usuario |

### Pedidos

| Método | Ruta | Descripción |
|---|---|---|
| POST | `/api/pedidos` | Crea un pedido: valida y descuenta stock |
| GET | `/api/pedidos` | Lista todos los pedidos |
| GET | `/api/pedidos/{id}` | Obtiene un pedido con sus líneas y total |
| PUT | `/api/pedidos/{id}/estado` | Cambia el estado (`{ "estado": "CONFIRMADO" }`) |

```json
POST /api/pedidos
{
  "usuarioId": 1,
  "itemsPedido": [
    { "productoId": 1, "cantidad": 2 },
    { "productoId": 4, "cantidad": 1 }
  ]
}
```

Respuesta (`201 Created`), resumida:

```json
{
  "id": 1,
  "usuario": { "id": 1, "nombre": "Juan Pérez", "email": "juan@techlab.com" },
  "fecha": "2026-12-02T18:30:00",
  "estado": "PENDIENTE",
  "lineas": [
    { "id": 1, "producto": { "id": 1, "nombre": "Café Premium" }, "cantidad": 2, "precioUnitario": 12.5, "subtotal": 25.0 },
    { "id": 2, "producto": { "id": 4, "nombre": "Té Verde" }, "cantidad": 1, "precioUnitario": 6.2, "subtotal": 6.2 }
  ],
  "total": 31.2
}
```

Estados posibles: `PENDIENTE`, `CONFIRMADO`, `ENVIADO`, `ENTREGADO`, `CANCELADO`.

### Errores

Los errores se manejan en un solo lugar (`ManejadorGlobalExcepciones`, con `@RestControllerAdvice`) y siempre responden con el mismo formato:

```json
{
  "fecha": "2026-12-02T18:31:00",
  "estado": 400,
  "error": "Bad Request",
  "mensaje": "Stock insuficiente para Prensa Francesa: pedido 100, disponible 5"
}
```

| Código | Cuándo |
|---|---|
| 400 Bad Request | Stock insuficiente, precio o stock negativo, categoría inexistente al crear un producto, pedido sin productos, cantidad ≤ 0, JSON mal formado |
| 404 Not Found | Producto, categoría, usuario o pedido inexistente |
| 409 Conflict | Eliminar una categoría que tiene productos, o un producto que figura en un pedido |

## Pruebas con Postman

La colección está en [`postman/TechLab-API.postman_collection.json`](postman/TechLab-API.postman_collection.json). Para usarla, en Postman ir a **Import** y elegir el archivo.

- Usa la variable `{{baseUrl}}` (por defecto `http://localhost:8080`).
- Incluye casos exitosos y de error. Cada petición tiene un test que verifica el código de respuesta.
- Los ids están pensados para una base recién cargada con los datos de prueba. Conviene ejecutarla en orden, con el **Collection Runner**.

## Frontend

El frontend es el [template de la cursada](https://github.com/emilianospinoso/proyecto-final-ecommerce), adaptado para consumir esta API. Está en `src/main/resources/static`, así que Spring Boot lo sirve en http://localhost:8080.

- Los productos se obtienen de `GET /api/productos` (antes venían de DummyJSON), con buscador por nombre.
- El carrito vive en el `localStorage` del navegador.
- Al comprar, se elige el usuario y el carrito se envía a `POST /api/pedidos`. Si no hay stock, se muestra el mensaje de la API y el carrito se conserva.

Los controllers tienen `@CrossOrigin`, así que el frontend también funciona si se abre desde otro origen (por ejemplo, Live Server).

## Estructura del proyecto

Organizado **por funcionalidad**, con las mismas capas en cada módulo: entidad, repository, service (interfaz + implementación) y controller.

```
src/main/java/com/techlab/
├── TechlabApplication.java        Clase principal (@SpringBootApplication)
├── productos/
│   ├── Producto.java              Entidad (tabla producto), @ManyToOne a Categoria
│   ├── ProductoRequest.java       DTO (record) con categoriaId
│   ├── ProductoRepository.java    JpaRepository + búsqueda por nombre
│   ├── ProductoService.java       Interfaz
│   ├── ProductoServiceImpl.java   Lógica y validaciones
│   └── ProductoController.java    /api/productos
├── categorias/                    Mismo esquema: /api/categorias
├── usuarios/                      Mismo esquema: /api/usuarios y el historial de pedidos
├── pedidos/
│   ├── Pedido.java                Entidad: usuario, fecha, estado, líneas y total
│   ├── LineaPedido.java           Producto, cantidad y precio unitario histórico
│   ├── EstadoPedido.java          enum
│   ├── PedidoRequest.java         DTO: usuarioId + itemsPedido
│   ├── ItemPedidoRequest.java     DTO: productoId + cantidad
│   ├── EstadoRequest.java         DTO para cambiar el estado
│   ├── PedidoRepository.java      JpaRepository + findByUsuarioId
│   ├── PedidoService.java
│   ├── PedidoServiceImpl.java     Validación de stock en dos fases (@Transactional)
│   └── PedidoController.java      /api/pedidos
├── excepciones/
│   ├── StockInsuficienteException.java
│   ├── RecursoNoEncontradoException.java
│   └── ManejadorGlobalExcepciones.java   @RestControllerAdvice
└── config/
    └── DatosIniciales.java        Datos de prueba (CommandLineRunner)
```

## Modelo de datos

```mermaid
erDiagram
    CATEGORIA ||--o{ PRODUCTO : agrupa
    USUARIO ||--o{ PEDIDO : realiza
    PEDIDO ||--|{ LINEA_PEDIDO : contiene
    PRODUCTO ||--o{ LINEA_PEDIDO : "figura en"

    CATEGORIA {
        bigint id PK
        varchar nombre
    }
    PRODUCTO {
        bigint id PK
        varchar nombre
        double precio
        varchar descripcion
        varchar imagen_url
        int stock
        bigint categoria_id FK
    }
    USUARIO {
        bigint id PK
        varchar nombre
        varchar email
    }
    PEDIDO {
        bigint id PK
        bigint usuario_id FK
        datetime fecha
        enum estado
    }
    LINEA_PEDIDO {
        bigint id PK
        bigint pedido_id FK
        bigint producto_id FK
        int cantidad
        double precio_unitario
    }
```

## Decisiones de diseño

- **Capas separadas.** El controller solo recibe la petición y arma la respuesta. La lógica está en el service y el acceso a datos en el repository. Un controller nunca usa un repository, y un módulo usa a otro a través de su service (por ejemplo, `PedidoServiceImpl` usa `ProductoService`).
- **Service como interfaz + implementación.** Los controllers dependen de la interfaz, y Spring inyecta la implementación por constructor.
- **DTOs para las peticiones.** `ProductoRequest` y `PedidoRequest` reflejan el JSON que llega (con ids, como `categoriaId`) y el service lo convierte en entidades.
- **Pedido en dos fases y transaccional.** Primero se valida todo (usuario, productos, cantidades y stock) y recién después se descuenta el stock. Si el mismo producto aparece varias veces, se valida la suma. El método es `@Transactional`: si algo falla, no queda nada a medio guardar.
- **`StockInsuficienteException` extiende `RuntimeException`.** En la preentrega era *checked*, pero `@Transactional` solo hace rollback automático ante excepciones *unchecked*.
- **Precio histórico.** `LineaPedido` guarda el precio al momento de la compra. Si el precio del producto cambia después, el total del pedido no cambia.
- **Relación unidireccional `Pedido → LineaPedido`.** Con `cascade = ALL`, al guardar el pedido se guardan sus líneas. La línea no referencia al pedido, lo que evita una recursión infinita al convertir a JSON.
- **Estado como `enum` guardado como texto** (`EnumType.STRING`), para que reordenar el `enum` no cambie el estado de los pedidos ya guardados.

## Autor

Nicolás Zalazar
