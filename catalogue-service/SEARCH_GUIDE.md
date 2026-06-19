# Búsqueda Avanzada de Libros en catalogue-service

Este documento describe cómo utilizar los diferentes métodos de búsqueda implementados en el `BookRepository`, `BookService` y `BookController`.

## Opciones de Búsqueda

### 1. Búsquedas Simples (Métodos de Naming)

Estos métodos usan la convención de nombres de Spring Data JPA.

#### Búsqueda por Título
```bash
GET /api/books/search/title?q=Harry
```
Retorna todos los libros cuyo título contenga "Harry" (case-insensitive).

#### Búsqueda por Autor
```bash
GET /api/books/search/author?q=Rowling
```

#### Búsqueda por Categoría
```bash
GET /api/books/search/category?q=Fantasía
```

#### Búsqueda por ISBN
```bash
GET /api/books/search/isbn?isbn=978-0-439-13959-5
```

#### Búsqueda por Rango de Valoración
```bash
GET /api/books/search/rating?from=4&to=5
```

#### Búsqueda por Visibilidad
```bash
GET /api/books/search/visible?visible=true
```

#### Búsqueda por Rango de Fechas
```bash
GET /api/books/search/date?from=2000-01-01&to=2010-12-31
```

---

### 2. Búsqueda Avanzada con @Query (Método Tradicional)

Este método utiliza la anotación `@Query` en el repositorio y acepta todos los parámetros como opcionales.

#### Endpoint
```bash
GET /api/books/search/advanced?title=Harry&author=Rowling&category=Fantasía&ratingFrom=4&ratingTo=5&visible=true&dateFrom=1997-01-01&dateTo=2007-12-31
```

#### Parámetros (todos opcionales):
- `title` - búsqueda LIKE en título
- `author` - búsqueda LIKE en autor
- `category` - búsqueda LIKE en categoría
- `isbn` - búsqueda exacta de ISBN
- `ratingFrom` - valoración mínima
- `ratingTo` - valoración máxima
- `visible` - verdadero/falso
- `dateFrom` - fecha de publicación desde
- `dateTo` - fecha de publicación hasta

#### Ejemplos:
```bash
# Solo libros visibles
GET /api/books/search/advanced?visible=true

# Libros de un rango de años
GET /api/books/search/advanced?dateFrom=2000-01-01&dateTo=2010-12-31

# Libros altamente valorados
GET /api/books/search/advanced?ratingFrom=4

# Combinación de filtros
GET /api/books/search/advanced?author=Asimov&category=Ciencia%20Ficción&ratingFrom=4&visible=true
```

---

### 3. Búsqueda con Specifications (POST + JSON)

Este es el método más flexible. Usa la anotación `@PostMapping` y acepta un objeto JSON con los filtros.

#### Endpoint
```bash
POST /api/books/search/filter
Content-Type: application/json
```

#### Body (todos los campos son opcionales):
```json
{
  "title": "Harry",
  "author": "Rowling",
  "category": "Fantasía",
  "publicationDateFrom": "1997-01-01",
  "publicationDateTo": "2007-12-31",
  "isbn": null,
  "ratingFrom": 4,
  "ratingTo": 5,
  "visible": true
}
```

#### Ventajas:
- Más legible y fácil de consumir desde aplicaciones cliente
- Maneja valores `null` correctamente
- Mejor para filtros complejos

#### Ejemplos con curl:
```bash
# Búsqueda simple por título
curl -X POST http://localhost:8080/api/books/search/filter \
  -H "Content-Type: application/json" \
  -d '{"title": "Harry"}'

# Búsqueda compleja
curl -X POST http://localhost:8080/api/books/search/filter \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Potter",
    "author": "Rowling",
    "ratingFrom": 4,
    "ratingTo": 5,
    "visible": true
  }'

# Solo libros de terror con valoración alta
curl -X POST http://localhost:8080/api/books/search/filter \
  -H "Content-Type: application/json" \
  -d '{
    "category": "Terror",
    "ratingFrom": 4
  }'
```

---

### 4. Búsqueda Combinada con Specifications Individuales

Similar a la búsqueda avanzada pero usa Specifications internamente (más flexible para futuras extensiones).

#### Endpoint
```bash
GET /api/books/search/combined?title=Harry&author=Rowling&category=Fantasía&ratingFrom=4&ratingTo=5
```

---

## Comparación de Métodos

| Método | Tipo | Parámetros | Caso de Uso |
|--------|------|-----------|-----------|
| **Simples** | GET | 1 parámetro | Búsquedas rápidas por un solo campo |
| **@Query (Advanced)** | GET | Múltiples (URL) | Filtros complejos vía URL |
| **Specifications (Filter)** | POST | JSON body | Clientes modernos, mejor UX |
| **Combined** | GET | Múltiples (URL) | Alternativa a @Query con mejor estructura interna |

---

## Implementación Interna

### Repository
- Extiende `JpaSpecificationExecutor<Book>` para soportar Specifications
- Métodos de naming (ej: `findByTitleContainingIgnoreCase`)
- Método `@Query` personalizado (`searchBooks`)

### Service
- `searchByTitle()`, `searchByAuthor()`, etc. para búsquedas simples
- `advancedSearch()` para la consulta @Query
- `filterBooks()` para Specifications
- `searchWithIndividualSpecs()` para combinación de Specifications

### Controller
- 9 endpoints de búsqueda diferentes
- Cada uno mapea a un método del servicio

---

## Ejemplos Completos

### Encontrar libros de Harry Potter de alta valoración
```bash
# Opción 1: GET simple
GET /api/books/search/advanced?title=Harry&author=Rowling&ratingFrom=4

# Opción 2: POST con JSON (recomendado)
POST /api/books/search/filter
{
  "title": "Harry",
  "author": "Rowling",
  "ratingFrom": 4
}
```

### Encontrar todos los libros publicados entre 2000 y 2020
```bash
GET /api/books/search/advanced?dateFrom=2000-01-01&dateTo=2020-12-31

# O con POST
POST /api/books/search/filter
{
  "publicationDateFrom": "2000-01-01",
  "publicationDateTo": "2020-12-31"
}
```

### Encontrar thrillers visibles con valoración mínima de 4
```bash
GET /api/books/search/combined?category=Thriller&ratingFrom=4&visible=true

# O con POST
POST /api/books/search/filter
{
  "category": "Thriller",
  "ratingFrom": 4,
  "visible": true
}
```

---

## Notas Técnicas

- **LIKE queries**: Utilizan `LOWER()` para búsquedas case-insensitive
- **Null handling**: Los parámetros `null` o vacíos se ignoran (no filtran)
- **Combinación de filtros**: Todos se combinan con `AND` lógico
- **Ordenamiento**: No incluido actualmente, pero puede extenderse con `Sort` parámetro
- **Paginación**: Puede añadirse con `Pageable` parámetro en el futuro

---

## Extensiones Futuras Recomendadas

1. Añadir **paginación** (`Pageable`)
2. Añadir **ordenamiento** (`Sort`)
3. Añadir búsqueda **full-text** con ElasticSearch
4. Añadir **caché** con Redis
5. Añadir **validación** más robusta en los DTOs
