# Sistema Ticketero

Sistema de gestión de tickets con notificaciones automáticas vía Telegram.

## 🚀 Características

- ✅ **API REST** completa para gestión de tickets
- ✅ **Notificaciones Telegram** automáticas
- ✅ **Schedulers** para recordatorios diarios y semanales
- ✅ **Validaciones** robustas con Jakarta Validation
- ✅ **Base de datos** PostgreSQL con Flyway migrations
- ✅ **Testing** completo (unitarios e integración)

## 📋 Endpoints API

### Tickets
```http
POST   /api/tickets                    # Crear ticket
GET    /api/tickets/{codigo}           # Buscar por código
GET    /api/tickets?nationalId=123     # Buscar por national_id
PUT    /api/tickets/{codigo}/status    # Actualizar estado
```

### Mensajes
```http
POST   /api/mensajes                   # Agregar mensaje
GET    /api/mensajes/ticket/{id}       # Mensajes por ticket
```

## 🛠️ Tecnologías

- **Java 21** con Records y Pattern Matching
- **Spring Boot 3.x** con arquitectura en capas
- **PostgreSQL** + Flyway migrations
- **Lombok** para reducir boilerplate
- **JUnit 5** + Mockito para testing
- **Telegram Bot API** para notificaciones

## 🏃‍♂️ Ejecutar

### Con Docker Compose
```bash
docker-compose up -d
```

### Desarrollo Local
```bash
./mvnw spring-boot:run
```

## ⚙️ Configuración

### Variables de Entorno
```env
TELEGRAM_BOT_TOKEN=tu_bot_token
TELEGRAM_CHAT_ID=tu_chat_id
POSTGRES_USER=ticketero
POSTGRES_PASSWORD=tu_password
POSTGRES_DB=ticketero_db
```

### Crear Bot de Telegram
1. Habla con [@BotFather](https://t.me/botfather)
2. Ejecuta `/newbot` y sigue instrucciones
3. Guarda el token generado
4. Obtén el chat_id del grupo/canal destino

## 🧪 Testing

```bash
# Ejecutar todos los tests
./mvnw test

# Tests específicos
./mvnw test -Dtest=TicketServiceTest
./mvnw test -Dtest=TicketControllerTest
```

## 📊 Schedulers

- **Diario (L-V 9:00 AM)**: Resumen de tickets abiertos
- **Semanal (Viernes 6:00 PM)**: Estadísticas completas

## 🏗️ Arquitectura

```
Controller → Service → Repository → Database
    ↓          ↓           ↓
  HTTP    Lógica      Data Access
             ↓
      TelegramService → Telegram API
```

## 📝 Ejemplos de Uso

### Crear Ticket
```json
POST /api/tickets
{
  "nationalId": "12345678",
  "mensajeInicial": "Necesito ayuda con mi consulta"
}
```

### Agregar Mensaje
```json
POST /api/mensajes
{
  "codigoReferencia": "TK12345678",
  "contenido": "Respuesta del ejecutivo",
  "enviadoPor": "EJECUTIVO"
}
```

## 🔧 Desarrollo

### Patrones Implementados
- **Repository Pattern** con Spring Data JPA
- **DTO Pattern** con Records (Java 21)
- **Service Layer** con lógica de negocio
- **Exception Handling** centralizado
- **Constructor Injection** con Lombok

### Base de Datos
```sql
-- Estructura principal
tickets (id, codigo_referencia, national_id, status, created_at, updated_at)
mensajes (id, contenido, enviado_por, created_at, ticket_id)
```

## 📈 Monitoreo

- **Actuator endpoints**: `/actuator/health`, `/actuator/info`
- **Logging**: Structured logging con Logback
- **Métricas**: Disponibles vía Spring Boot Actuator