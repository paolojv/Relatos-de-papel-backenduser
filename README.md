# Relatos de Papel - Backend

Backend de microservicios para la plataforma Relatos de Papel.

## Servicios principales

- `gatewaycloud` (puerto `8080`): entrada principal de la API
- `catalogue-service` (puerto `8081`): catálogo de libros
- `order-service` (puerto `8082`): órdenes
- `users-service` (puerto `8083`): autenticación y usuarios
- `comms-service` (puerto `8091`): notificaciones por correo y chat IA (Gemini)
- `eurekaserver` (puerto `8761`): service discovery

Infraestructura local:

- PostgreSQL (3 instancias)
- Redis
- RabbitMQ (`5672`, panel `15672`)
- Elasticsearch (`9200`)

## Requisitos

- Docker Desktop
- Docker Compose

## Configuración rápida

1. Copiar variables de entorno:

```powershell
Copy-Item .env.example .env
```

2. Editar `.env` con tus claves reales:

- `GEMINI_API_KEY`
- `SMTP_USERNAME`
- `SMTP_PASSWORD` (App Password si usas Gmail)
- `SMTP_FROM`

## Levantar entorno

```powershell
docker compose up -d --build
```

## Verificar servicios

```powershell
docker compose ps
```

## Ver logs

```powershell
docker compose logs -f comms-service
```

## Prueba de envío de correo (demo)

Publicar evento de orden en RabbitMQ:

```powershell
$eventPayload = '{"orderId":10020,"customerEmail":"tu_correo@dominio.com","customerName":"Demo","totalAmount":123.45}'
$body = @{ properties=@{}; routing_key='orders.created'; payload=$eventPayload; payload_encoding='string' } | ConvertTo-Json -Depth 5
$pair = 'guest:guest'
$bytes = [Text.Encoding]::ASCII.GetBytes($pair)
$basic = [Convert]::ToBase64String($bytes)
$headers = @{ Authorization = "Basic $basic" }
Invoke-RestMethod -Method Post -Uri "http://localhost:15672/api/exchanges/%2F/orders.events.exchange/publish" -Headers $headers -ContentType "application/json" -Body $body
```

Confirmar en logs:

- `OrderCreatedEvent recibido`
- `Email de pedido aceptado enviado`

## Notas de presentación

- El chat IA usa WebSocket en `/ws/support` desde `comms-service`.
- El gateway HTTP queda en `http://localhost:8080`.
