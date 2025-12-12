# RF-006: Consultar Estado del Ticket

**Descripción:** El sistema debe permitir al cliente consultar en cualquier momento el estado actual de su ticket, mostrando información actualizada sobre posición en cola, tiempo estimado, estado actual, y ejecutivo asignado si aplica. La consulta puede realizarse por UUID o número de ticket.

**Prioridad:** Media

**Actor Principal:** Cliente

## Precondiciones
- Ticket existe en el sistema
- Sistema de consultas operativo
- Base de datos accesible

## Reglas de Negocio Aplicables
- **RN-009:** Estados válidos de ticket
- **RN-010:** Cálculo actualizado de tiempo estimado

## Criterios de Aceptación (Gherkin)

### Escenario 1: Consulta por UUID - ticket EN_ESPERA
```gherkin
Given existe ticket con codigoReferencia "a1b2c3d4-e5f6-7g8h-9i0j-k1l2m3n4o5p6"
And el ticket tiene numero "P05", status EN_ESPERA, positionInQueue 3
When se consulta GET /api/tickets/a1b2c3d4-e5f6-7g8h-9i0j-k1l2m3n4o5p6
Then el sistema retorna HTTP 200 con JSON:
  {
    "codigoReferencia": "a1b2c3d4-e5f6-7g8h-9i0j-k1l2m3n4o5p6",
    "numero": "P05",
    "status": "EN_ESPERA",
    "queueType": "PERSONAL_BANKER",
    "positionInQueue": 3,
    "estimatedWaitMinutes": 45,
    "createdAt": "2025-12-15T09:30:00Z",
    "assignedAdvisor": null,
    "assignedModuleNumber": null,
    "lastUpdated": "2025-12-15T10:15:00Z"
  }
```

### Escenario 2: Consulta por número - ticket ATENDIENDO
```gherkin
Given ticket "E02" está siendo atendido por "Ana López" en módulo 3
When se consulta GET /api/tickets/E02/position
Then el sistema retorna:
  {
    "numero": "E02",
    "status": "ATENDIENDO",
    "queueType": "EMPRESAS",
    "positionInQueue": 0,
    "estimatedWaitMinutes": 0,
    "assignedAdvisor": "Ana López",
    "assignedModuleNumber": 3,
    "serviceStartTime": "2025-12-15T10:20:00Z"
  }
```

### Escenario 3: Consulta ticket COMPLETADO
```gherkin
Given ticket "C08" fue completado hace 30 minutos
When se consulta el ticket
Then el sistema retorna:
  {
    "numero": "C08",
    "status": "COMPLETADO",
    "queueType": "CAJA",
    "completedAt": "2025-12-15T09:45:00Z",
    "serviceTime": 7,
    "attendedBy": "Carlos Ruiz"
  }
```

### Escenario 4: Ticket no existe
```gherkin
Given no existe ticket con numero "X99"
When se consulta GET /api/tickets/X99/position
Then el sistema retorna HTTP 404 con JSON:
  {
    "error": "TICKET_NO_ENCONTRADO",
    "mensaje": "No existe ticket con número X99",
    "codigo": "TICKET_404"
  }
```

### Escenario 5: Actualización automática de posición
```gherkin
Given ticket "G01" tenía positionInQueue = 2 hace 5 minutos
And otro ticket fue atendido mientras tanto
When se consulta el estado actual
Then el sistema recalcula y retorna positionInQueue = 1
And estimatedWaitMinutes actualizado = 30
And lastUpdated = timestamp actual
```

## Postcondiciones
- Información actualizada retornada al cliente
- Posición y tiempo recalculados si es necesario
- Consulta registrada en auditoría
- Cache actualizado para futuras consultas

## Endpoints HTTP
- `GET /api/tickets/{codigoReferencia}` - Consulta por UUID
- `GET /api/tickets/{numero}/position` - Consulta por número