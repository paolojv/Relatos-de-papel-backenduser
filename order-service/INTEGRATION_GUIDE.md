# Integración de order-service con catalogue-service

Este documento explica cómo `order-service` se comunica con `catalogue-service` usando un cliente HTTP balanceado con Eureka.

## Arquitectura

```
┌──────────────────┐
│  order-service   │
│   (puerto 8082)  │
└────────┬─────────┘
         │
         │ RestClient @LoadBalanced
         │ (Eureka Service Discovery)
         │
         ▼
┌──────────────────────┐
│ Eureka Server        │ ◄─── Ambos servicios registrados
│  (puerto 8761)       │      en Eureka
└─────────────────────┘
         │
         │ Resuelve: "catalogue-service"
         │           ↓
         ▼           http://catalogue-service/api/books/{id}
┌──────────────────────┐
│catalogue-service     │
│   (puerto 8080)      │
└──────────────────────┘
```

## Cliente HTTP Balanceado

### ¿Qué es @LoadBalanced?

`@LoadBalanced` es una anotación de Spring Cloud que intercepta las llamadas HTTP del `RestClient` para:
1. **Resolver nombres de servicios** usando Eureka (ej: `catalogue-service` → `http://localhost:8080`)
2. **Implementar balanceo de carga** si hay múltiples instancias del servicio
3. **Reintentar automáticamente** si falla una instancia

### Configuración en order-service

```java
@Configuration
public class CatalogueServiceClientConfig {

    @Bean
    @LoadBalanced
    public RestClient.Builder loadBalancedRestClientBuilder() {
        return RestClient.builder();
    }

    @Bean
    public RestClient catalogueServiceRestClient(RestClient.Builder builder) {
        return builder.build();
    }
}
```

### Cliente CatalogueServiceClient

El cliente expone tres métodos principales:

#### 1. `getBook(Long bookId)` - Búsqueda Opcional
```java
Optional<BookResponse> getBook(Long bookId)
```
Retorna un `Optional<BookResponse>` con los datos del libro o vacío si no existe.

#### 2. `isBookAvailable(Long bookId)` - Verificación Booleana
```java
boolean isBookAvailable(Long bookId)
```
Retorna `true` si el libro existe Y está visible (`visible=true`).

#### 3. `validateBook(Long bookId)` - Validación Estricta
```java
BookResponse validateBook(Long bookId) throws RuntimeException
```
Valida que:
- El libro existe en el catálogo
- El libro NO está oculto (`visible=false`)

Lanza `RuntimeException` si alguna validación falla.

---

## Flujo de Creación de Orden

### 1. Cliente hace POST a /api/orders

```bash
curl -X POST http://localhost:8082/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "userId": 1,
    "bookId": 5,
    "purchaseDate": "2026-06-17T10:30:00"
  }'
```

### 2. OrderController recibe la solicitud

```java
@PostMapping
public ResponseEntity<?> createOrder(@Valid @RequestBody Order order) {
    try {
        Order savedOrder = service.createOrder(order);
        // ...
    } catch (RuntimeException ex) {
        return ResponseEntity.badRequest().body(new ErrorResponse(ex.getMessage()));
    }
}
```

### 3. OrderService valida el libro

```java
public Order createOrder(Order order) {
    // Llamada a catalogue-service vía cliente HTTP balanceado
    BookResponse book = catalogueServiceClient.validateBook(order.getBookId());
    
    // Si llegamos aquí, el libro existe y está visible
    order.setStatus("PENDING");
    return repository.save(order);
}
```

### 4. CatalogueServiceClient hace llamada HTTP con Eureka

```java
public BookResponse validateBook(Long bookId) {
    Optional<BookResponse> book = getBook(bookId);
    
    if (book.isEmpty()) {
        throw new RuntimeException("El libro con ID " + bookId + " no existe en el catálogo");
    }
    
    if (!Boolean.TRUE.equals(book.get().getVisible())) {
        throw new RuntimeException("El libro con ID " + bookId + " está oculto");
    }
    
    return book.get();
}
```

### 5. Resolución con Eureka

La anotación `@LoadBalanced` intercepta la URL:
```java
BookResponse book = restClient
        .get()
        .uri("http://catalogue-service/api/books/{id}", bookId)  // ◄─ Nombre del servicio
        .retrieve()
        .body(BookResponse.class);
```

Eureka resuelve `catalogue-service` a su IP real:
```
http://catalogue-service/api/books/5
     ↓ (Eureka Service Discovery)
http://localhost:8080/api/books/5
```

### 6. Respuesta exitosa

```json
{
  "id": 5,
  "title": "Harry Potter y la Piedra Filosofal",
  "author": "J.K. Rowling",
  "category": "Fantasía",
  "visible": true,
  "rating": 5
}
```

### 7. Orden creada

```json
{
  "id": 1,
  "userId": 1,
  "bookId": 5,
  "purchaseDate": "2026-06-17T10:30:00",
  "status": "PENDING",
  "createdAt": "2026-06-17T10:35:12",
  "updatedAt": "2026-06-17T10:35:12"
}
```

---

## Casos de Error

### 1. Libro no existe

**Request:**
```bash
POST /api/orders
{ "userId": 1, "bookId": 999 }
```

**Response (400 Bad Request):**
```json
{
  "error": "El libro con ID 999 no existe en el catálogo",
  "timestamp": 1718617512000
}
```

### 2. Libro está oculto

**Request:**
```bash
POST /api/orders
{ "userId": 1, "bookId": 5 }
```

**Assumiendo visible=false en catalogue-service:**

**Response (400 Bad Request):**
```json
{
  "error": "El libro con ID 5 está oculto y no puede ser ordenado",
  "timestamp": 1718617512000
}
```

### 3. catalogue-service no responde

**Request:**
```bash
POST /api/orders
{ "userId": 1, "bookId": 5 }
```

**Si catalogue-service está caído:**

**Response (500 Internal Server Error):**
```json
{
  "error": "Error comunicándose con catalogue-service: Connection refused",
  "timestamp": 1718617512000
}
```

---

## Endpoints de order-service

### Crear Orden (con validación)
```bash
POST /api/orders
```
Valida libro en catalogue-service antes de crear orden.

### Obtener Todas las Órdenes
```bash
GET /api/orders
```

### Obtener Orden por ID
```bash
GET /api/orders/{id}
```

### Obtener Órdenes de un Usuario
```bash
GET /api/orders/user/{userId}
```

### Obtener Órdenes de un Libro
```bash
GET /api/orders/book/{bookId}
```

### Verificar Disponibilidad de Libro
```bash
GET /api/orders/check/book/{bookId}
```
Llama a catalogue-service para verificar si el libro está disponible.

**Response:**
```json
{
  "bookId": 5,
  "available": true
}
```

### Obtener Detalles del Libro
```bash
GET /api/orders/book-details/{bookId}
```
Obtiene información del libro desde catalogue-service.

### Confirmar Orden
```bash
PATCH /api/orders/{id}/confirm
```

### Cancelar Orden
```bash
PATCH /api/orders/{id}/cancel
```

### Actualizar Orden
```bash
PUT /api/orders/{id}
```

### Eliminar Orden
```bash
DELETE /api/orders/{id}
```

### Verificar Historial de Compra
```bash
GET /api/orders/user/{userId}/purchased/{bookId}
```
Comprueba si un usuario ya compró un libro específico.

---

## Alternativa: WebClient

Si prefieres usar `WebClient` (más moderno y reactivo), aquí está la configuración:

### Agregar dependencia a pom.xml:
```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-webflux</artifactId>
</dependency>
```

### Configuración con @LoadBalanced:
```java
@Configuration
public class WebClientConfig {

    @Bean
    @LoadBalanced
    public WebClient.Builder loadBalancedWebClientBuilder() {
        return WebClient.builder();
    }
}
```

### Cliente WebClient:
```java
@Service
public class CatalogueServiceClient {

    private final WebClient.Builder webClientBuilder;
    private static final String CATALOGUE_SERVICE_URL = "http://catalogue-service";

    public CatalogueServiceClient(WebClient.Builder webClientBuilder) {
        this.webClientBuilder = webClientBuilder;
    }

    public Mono<BookResponse> getBook(Long bookId) {
        return webClientBuilder.build()
                .get()
                .uri(CATALOGUE_SERVICE_URL + "/api/books/{id}", bookId)
                .retrieve()
                .bodyToMono(BookResponse.class);
    }
}
```

---

## Comparativa: RestClient vs WebClient

| Aspecto | RestClient | WebClient |
|--------|-----------|-----------|
| Sincrónico | ✅ Sí | ❌ No (reactivo) |
| Complejidad | ✅ Baja | ⚠️ Media |
| Performance | ✅ Bueno | ✅ Excelente (no-blocking) |
| Spring Boot 3.5+ | ✅ Recomendado | ✅ Alternativa |
| Código | ✅ Más simple | ⚠️ Más verbose |

**Recomendación**: Para aplicaciones simples, usa **RestClient**. Para microservicios de alta carga, usa **WebClient**.

---

## Troubleshooting

### El cliente no puede resolver "catalogue-service"
- ✅ Verifica que catalogue-service está registrado en Eureka
- ✅ Verifica que la URL sea `http://catalogue-service` (sin puerto)
- ✅ Revisa logs de Eureka

### Timeout en llamadas a catalogue-service
- ✅ Aumenta timeouts en RestClient
- ✅ Verifica que catalogue-service esté respondiendo

### "Connection refused" en catalogue-service
- ✅ Verifica que catalogue-service está ejecutándose
- ✅ Verifica el puerto (8080 por defecto)

---

## Extensiones Futuras

1. **Implementar Circuit Breaker** con Resilience4j
2. **Agregar retry automático** en caso de fallo
3. **Implementar caching** de resultados de libros
4. **Agregar timeout configurable** a nivel de propiedades
5. **Usar WebClient** para mejor performance con alta concurrencia
