# RF-008: Registrar Auditoría de Eventos

**Descripción:** El sistema debe registrar automáticamente todos los eventos relevantes del sistema para trazabilidad, análisis y cumplimiento normativo. Cada evento incluye timestamp, tipo de evento, actor involucrado, entidad afectada, y cambios de estado realizados.

**Prioridad:** Alta

**Actor Principal:** Sistema (automatizado)

## Precondiciones
- Sistema de auditoría inicializado
- Base de datos de auditoría operativa
- Eventos configurados para captura

## Modelo de Datos (Entidad AuditLog)
- **id:** BIGSERIAL (primary key)
- **timestamp:** TIMESTAMP, momento exacto del evento
- **eventType:** String, tipo de evento (TICKET_CREADO, TICKET_ASIGNADO, etc.)
- **actor:** String, quien ejecutó la acción (cliente, sistema, supervisor)
- **entityType:** String, tipo de entidad afectada (TICKET, ADVISOR, MESSAGE)
- **entityId:** String, identificador de la entidad
- **oldState:** JSON, estado anterior (nullable)
- **newState:** JSON, estado posterior (nullable)
- **additionalData:** JSON, información adicional del contexto
- **ipAddress:** String, dirección IP del origen (nullable)
- **userAgent:** String, agente de usuario (nullable)

## Eventos a Auditar
- **TICKET_CREADO:** Creación de nuevo ticket
- **TICKET_ASIGNADO:** Asignación a asesor
- **TICKET_COMPLETADO:** Finalización de atención
- **TICKET_CANCELADO:** Cancelación de ticket
- **MENSAJE_ENVIADO:** Envío exitoso de mensaje Telegram
- **MENSAJE_FALLIDO:** Fallo en envío de mensaje
- **ASESOR_ESTADO_CAMBIADO:** Cambio de estado de asesor
- **DASHBOARD_ACCEDIDO:** Acceso al panel de supervisión

## Reglas de Negocio Aplicables
- **RN-011:** Auditoría obligatoria para eventos críticos
- Retención: 2 años mínimo
- Inmutabilidad: registros no pueden modificarse

## Criterios de Aceptación (Gherkin)

### Escenario 1: Auditoría de creación de ticket
```gherkin
Given un cliente crea un ticket C05 a las 10:30:00
When el sistema procesa la creación exitosamente
Then el sistema registra en audit_log:
  {
    "timestamp": "2025-12-15T10:30:00.123Z",
    "eventType": "TICKET_CREADO",
    "actor": "CLIENTE",
    "entityType": "TICKET",
    "entityId": "C05",
    "oldState": null,
    "newState": {
      "numero": "C05",
      "status": "EN_ESPERA",
      "queueType": "CAJA",
      "nationalId": "12345678-9",
      "positionInQueue": 3
    },
    "additionalData": {
      "branchOffice": "Sucursal Centro",
      "terminal": "TERMINAL_01"
    },
    "ipAddress": "192.168.1.100",
    "userAgent": "TicketTerminal/1.0"
  }
```

### Escenario 2: Auditoría de asignación de ticket
```gherkin
Given ticket P08 es asignado a asesor "Ana López"
When la asignación se completa
Then el sistema registra:
  {
    "timestamp": "2025-12-15T10:45:30.456Z",
    "eventType": "TICKET_ASIGNADO",
    "actor": "SISTEMA",
    "entityType": "TICKET",
    "entityId": "P08",
    "oldState": {
      "status": "EN_ESPERA",
      "assignedAdvisor": null,
      "assignedModuleNumber": null
    },
    "newState": {
      "status": "ATENDIENDO",
      "assignedAdvisor": "Ana López",
      "assignedModuleNumber": 2
    },
    "additionalData": {
      "assignmentAlgorithm": "LOAD_BALANCING",
      "advisorTicketsCount": 5
    }
  }
```

### Escenario 3: Auditoría de envío de mensaje
```gherkin
Given se envía mensaje de confirmación para ticket E03
When Telegram API retorna éxito
Then el sistema registra:
  {
    "timestamp": "2025-12-15T10:32:15.789Z",
    "eventType": "MENSAJE_ENVIADO",
    "actor": "SISTEMA",
    "entityType": "MESSAGE",
    "entityId": "MSG_12345",
    "oldState": {
      "estadoEnvio": "PENDIENTE",
      "intentos": 0
    },
    "newState": {
      "estadoEnvio": "ENVIADO",
      "intentos": 1,
      "telegramMessageId": "987654321"
    },
    "additionalData": {
      "plantilla": "totem_ticket_creado",
      "ticketNumero": "E03",
      "telegramChatId": "123456789"
    }
  }
```

### Escenario 4: Auditoría de cambio de estado de asesor
```gherkin
Given supervisor cambia estado de asesor de AVAILABLE a OFFLINE
When el cambio se aplica
Then el sistema registra:
  {
    "timestamp": "2025-12-15T12:00:00.000Z",
    "eventType": "ASESOR_ESTADO_CAMBIADO",
    "actor": "SUPERVISOR",
    "entityType": "ADVISOR",
    "entityId": "3",
    "oldState": {
      "status": "AVAILABLE",
      "assignedTicketsCount": 8
    },
    "newState": {
      "status": "OFFLINE",
      "assignedTicketsCount": 8
    },
    "additionalData": {
      "reason": "Almuerzo",
      "supervisorId": "SUP_001"
    },
    "ipAddress": "192.168.1.50",
    "userAgent": "Mozilla/5.0 (Dashboard)"
  }
```

### Escenario 5: Consulta de auditoría por entidad
```gherkin
Given existen múltiples eventos para ticket "P05"
When se consulta GET /api/admin/audit/ticket/P05
Then el sistema retorna historial completo:
  [
    {
      "timestamp": "2025-12-15T09:30:00Z",
      "eventType": "TICKET_CREADO",
      "actor": "CLIENTE"
    },
    {
      "timestamp": "2025-12-15T10:15:00Z",
      "eventType": "TICKET_ASIGNADO",
      "actor": "SISTEMA",
      "additionalData": {
        "assignedAdvisor": "Juan Pérez"
      }
    },
    {
      "timestamp": "2025-12-15T10:35:00Z",
      "eventType": "TICKET_COMPLETADO",
      "actor": "ASESOR"
    }
  ]
```

## Postcondiciones
- Evento registrado inmutablemente en base de datos
- Timestamp preciso con milisegundos
- Información contextual completa capturada
- Disponible para consultas y reportes
- Cumplimiento normativo asegurado

## Endpoints HTTP
- `GET /api/admin/audit/ticket/{id}` - Auditoría por ticket
- `GET /api/admin/audit/advisor/{id}` - Auditoría por asesor
- `GET /api/admin/audit/events` - Consulta general con filtros