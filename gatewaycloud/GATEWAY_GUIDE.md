# Spring Cloud Gateway - Configuración Avanzada

Este documento explica cómo usar Spring Cloud Gateway en `gatewaycloud` para interceptar, traducir y transformar peticiones HTTP hacia los microservicios internos.

## Arquitectura

```
┌─────────────┐
│   Cliente   │
└──────┬──────┘
       │ HTTP Request
       ▼
┌──────────────────────────────────────┐
│  Spring Cloud Gateway (8080)         │
│  - Filtros personalizados            │
│  - Reescritura de rutas              │
│  - Transformación de métodos         │
│  - Autenticación/Autorización        │
└──────────────────────────────────────┘
       │ HTTP Request (traducida)
       ├─────────────────────┬──────────────────┬──────────────┐
       ▼                     ▼                  ▼              ▼
   ┌────────────┐       ┌──────────┐      ┌──────────┐   ┌──────────┐
   │ Eureka     │◄──────│catalogue-│      │ order-   │   │   Otros  │
   │(Discovery) │       │service   │      │service   │   │servicios │
   └────────────┘       └──────────┘      └──────────┘   └──────────┘
```

## Filtros Personalizados Implementados

### 1. RequestTransformationFilter
**Propósito:** Modificar la solicitud antes de enviarla al backend

**Parámetros:**
- `changeMethod` - Cambiar método HTTP (GET → POST, etc.)
- `oldPath` - Patrón a buscar en la URL
- `rewritePath` - Nueva ruta
- `addHeader` - Nombre del header a agregar
- `headerValue` - Valor del header
- `addQueryParam` - Parámetro query a agregar
- `queryParamValue` - Valor del parámetro

**Ejemplos:**
```yaml
filters:
  # POST /search → GET /api/books/search/combined
  - RequestTransformationFilter=changeMethod=GET,oldPath=/search,rewritePath=/api/books/search/combined
  
  # Agregar parámetro query
  - RequestTransformationFilter=addQueryParam=visible,queryParamValue=true
  
  # Agregar header personalizado
  - RequestTransformationFilter=addHeader=X-Service-Version,headerValue=2.0
```

### 2. AuthenticationFilter
**Propósito:** Validar autenticación (API-Key, Bearer tokens)

**Parámetros:**
- `headerName` - Nombre del header con autenticación (default: "Authorization")
- `validToken` - Token esperado

**Ejemplos:**
```yaml
filters:
  # Validar API-Key
  - AuthenticationFilter=headerName=X-API-Key,validToken=relatos-2025
  
  # Validar Bearer token
  - AuthenticationFilter=headerName=Authorization,validToken=jwt-token-here
```

**Comportamiento:**
- ✅ Token válido → Continúa + agrega headers internos
- ❌ Token inválido → 403 Forbidden
- ❌ Header faltante → 401 Unauthorized

### 3. ResponseModificationFilter
**Propósito:** Agregar headers a respuestas (CORS, versión, etc.)

**Headers agregados automáticamente:**
- `X-Gateway-Version: 1.0`
- `X-Service-Name: relatos-de-papel-gateway`
- `X-Response-Timestamp: <timestamp>`
- `Access-Control-Allow-Origin: *`
- `Access-Control-Allow-Methods: GET, POST, PUT, DELETE, PATCH, OPTIONS`
- `Access-Control-Allow-Headers: Content-Type, Authorization`

### 4. LoggingFilter
**Propósito:** Registrar todas las peticiones y respuestas

**Registra:**
- Método HTTP
- Ruta
- IP remota
- Headers
- Código de estado
- Duración total

---

## Rutas Configuradas

### Ruta 1: catalogue-service (Básica)
```yaml
predicates:
  - Path=/api/books/**
  - Method=GET,POST,PUT,DELETE
uri: lb://catalogue-service
```

**Ejemplos:**
```bash
GET /api/books          → catalogue-service GET /api/books
POST /api/books         → catalogue-service POST /api/books
GET /api/books/5        → catalogue-service GET /api/books/5
```

### Ruta 2: order-service (Con Autenticación)
```yaml
predicates:
  - Path=/api/orders/**
  - Method=POST
filters:
  - AuthenticationFilter=headerName=X-API-Key,validToken=relatos-2025
```

**Ejemplos:**
```bash
# Válido (con API-Key)
POST /api/orders 
Header: X-API-Key: relatos-2025
→ order-service POST /api/orders

# Inválido (sin API-Key)
POST /api/orders
→ 401 Unauthorized

# Inválido (API-Key incorrecta)
POST /api/orders
Header: X-API-Key: wrong-key
→ 403 Forbidden
```

### Ruta 3: Búsqueda Avanzada (Traducción POST → GET)
```yaml
path: /api/search
method: POST
uri: lb://catalogue-service
filters:
  - RequestTransformationFilter=changeMethod=GET,oldPath=/api/search,rewritePath=/api/books/search/combined
```

**Comportamiento:**
```
Cliente:  POST /api/search
                    ↓ (Traducción)
Gateway:  GET /api/books/search/combined
                    ↓
Backend:  catalogue-service responde con resultados combinados
```

### Ruta 4: Verificar Disponibilidad de Libros
```yaml
path: /api/availability/**
uri: lb://order-service
filters:
  - RequestTransformationFilter=oldPath=/api/availability,rewritePath=/api/orders/check/book
```

**Ejemplos:**
```bash
GET /api/availability/5
→ GET /api/orders/check/book/5
→ {
    "bookId": 5,
    "available": true
  }
```

### Ruta 5: API Pública (Sin /api)
```yaml
path: /books/**
uri: lb://catalogue-service
filters:
  - RequestTransformationFilter=oldPath=/books,rewritePath=/api/books
  - AddRequestHeader=X-Public-Access,true
```

**Ejemplos:**
```bash
GET /books/5
→ GET /api/books/5
  Header: X-Public-Access: true
```

---

## Filtros Built-in de Spring Cloud Gateway

### StripPrefix
Remover N segmentos del path:
```yaml
filters:
  - StripPrefix=1  # Remover 1 segmento
  - StripPrefix=2  # Remover 2 segmentos
```

**Ejemplos:**
```bash
GET /v1/api/books/5
StripPrefix=1 → /api/books/5
StripPrefix=2 → /books/5
```

### RewritePath
Reescribir path con regex:
```yaml
filters:
  - RewritePath=/api/books/(?<segment>.*), /api/books/$\{segment}
```

### AddRequestHeader
Agregar header a solicitud:
```yaml
filters:
  - AddRequestHeader=X-Service,internal-service
  - AddRequestHeader=X-Version,2.0
```

### SetPath
Establecer path completamente:
```yaml
filters:
  - SetPath=/api/books/{id}
```

### PrefixPath
Agregar prefijo al path:
```yaml
filters:
  - PrefixPath=/api
  # /books/5 → /api/books/5
```

### CircuitBreaker
Proteger llamadas con circuit breaker:
```yaml
filters:
  - name: CircuitBreaker
    args:
      name: myCircuitBreaker
      fallbackUri: forward:/fallback
```

---

## Predicados Avanzados

### Path
```yaml
predicates:
  - Path=/api/books/**
```

### Method
```yaml
predicates:
  - Method=GET,POST,PUT
```

### Header
```yaml
predicates:
  - Header=X-Request-Id, .*
```

### Host
```yaml
predicates:
  - Host=relatos-de-papel.local
```

### Query Parameter
```yaml
predicates:
  - Query=version,2.*
```

### Remote Address
```yaml
predicates:
  - RemoteAddr=192.168.1.1/24
```

### Combinación de predicados
```yaml
predicates:
  - Path=/api/books/**
  - Method=POST
  - Header=X-API-Key, .*
```

---

## Ejemplos Prácticos

### Ejemplo 1: API Versionada

**Request:**
```bash
GET /v1/catalogue/books/5
```

**Configuración Gateway:**
```yaml
- id: api-v1
  uri: lb://catalogue-service
  predicates:
    - Path=/v1/catalogue/**
  filters:
    - StripPrefix=2
    - AddRequestHeader=X-API-Version,1.0
```

**Backend recibe:**
```bash
GET /books/5
Header: X-API-Version: 1.0
```

### Ejemplo 2: Admin Portal

**Request:**
```bash
POST /admin/create-order
Header: X-Admin-Token: secret-admin-key
Body: { "userId": 1, "bookId": 5 }
```

**Configuración:**
```yaml
- id: admin-orders
  uri: lb://order-service
  predicates:
    - Path=/admin/**
    - Header=X-Admin-Token, .*
  filters:
    - RequestTransformationFilter=changeMethod=POST,oldPath=/admin/create-order,rewritePath=/api/orders
    - AuthenticationFilter=headerName=X-Admin-Token,validToken=secret-admin-key
```

**Backend recibe:**
```bash
POST /api/orders
Header: X-Admin-Token: secret-admin-key
Header: X-User-Authenticated: true
Header: X-Auth-Timestamp: 1718617512000
Body: { "userId": 1, "bookId": 5 }
```

### Ejemplo 3: Búsqueda Inteligente

**Cliente usa:**
```bash
# Buscar libros de Rowling
POST /api/search
Content-Type: application/json
{ "author": "Rowling" }
```

**Configuración traduce a:**
```bash
GET /api/books/search/combined?author=Rowling
```

**Sin modificar cliente ni backend:**
```yaml
- id: smart-search
  uri: lb://catalogue-service
  predicates:
    - Path=/api/search
    - Method=POST
  filters:
    - RequestTransformationFilter=changeMethod=GET,oldPath=/api/search,rewritePath=/api/books/search/combined
```

---

## Testing

### Test 1: Ruta básica
```bash
curl -X GET http://localhost:8080/api/books/1
```

### Test 2: Con autenticación
```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -H "X-API-Key: relatos-2025" \
  -d '{"userId": 1, "bookId": 5}'
```

### Test 3: Traducción de método
```bash
curl -X POST http://localhost:8080/api/search \
  -H "Content-Type: application/json" \
  -d '{"author": "Asimov"}'
# Gateway traduce internamente a GET /api/books/search/combined
```

### Test 4: Verificar headers de respuesta
```bash
curl -i http://localhost:8080/api/books/1
# Verifica:
# X-Gateway-Version: 1.0
# X-Service-Name: relatos-de-papel-gateway
# X-Response-Timestamp: ...
# Access-Control-Allow-Origin: *
```

---

## Logs Esperados

```
2026-06-17 10:35:12 [reactor-http-epoll-1] INFO  LoggingFilter - >>> ENTRADA | Método: POST | Ruta: /api/orders | Remota: 192.168.1.100:54321
2026-06-17 10:35:12 [reactor-http-epoll-1] DEBUG LoggingFilter - Header: X-API-Key = [relatos-2025]
2026-06-17 10:35:12 [reactor-http-epoll-1] INFO  AuthenticationFilter - ✓ AUTENTICACIÓN EXITOSA | Token válido
2026-06-17 10:35:12 [reactor-http-epoll-1] DEBUG GatewayConfig - Redirigiendo a: lb://order-service
2026-06-17 10:35:13 [reactor-http-epoll-2] INFO  LoggingFilter - <<< SALIDA | Código: 201 CREATED | Duración: 1234ms
```

---

## Mejores Prácticas

1. **Usar loadbalancer:**
   ```yaml
   uri: lb://service-name  # NO: uri: http://localhost:8080
   ```

2. **Configurar order en filtros:**
   - Autenticación primero
   - Transformación después
   - Logging al final

3. **Predicados específicos:**
   - Combina Path + Method para mayor precisión
   - Evita conflictos entre rutas

4. **Headers personalizados:**
   - Prefija con `X-` para headers personalizados
   - Documenta su propósito

5. **Logging y Monitoreo:**
   - Activa DEBUG para desarrollo
   - En producción usa INFO
   - Integra con ELK, Prometheus, etc.

---

## Troubleshooting

### El gateway retorna 404
- Verificar que la ruta coincide con un patrón en `application.yml`
- Verificar el orden de rutas (más específica primero)

### Los servicios no se resuelven
- Verificar que están registrados en Eureka
- Verificar Eureka está corriendo en http://localhost:8761

### Autenticación siempre falla
- Verificar formato del token (Bearer, plain, etc.)
- Verificar que el header name es correcto
- Revisar logs de autenticación

### Headers no se agregan
- Verificar FilterFactory está implementado correctamente
- Verificar orden de filtros

### CORS no funciona
- Verificar que ResponseModificationFilter está activo
- Verificar headers de respuesta con `curl -i`

---

## Extensiones Futuras

1. **Rate Limiting** - Limitar peticiones por IP/usuario
2. **JWT Validation** - Validar JWT tokens complejos
3. **Request Body Transform** - Modificar JSON request
4. **Response Body Transform** - Modificar JSON response
5. **Distributed Tracing** - Integrar con Sleuth + Zipkin
6. **API Documentation** - Generar Swagger automáticamente
7. **Canary Deployments** - Ruteo por peso
8. **Request Caching** - Cache de respuestas GET
