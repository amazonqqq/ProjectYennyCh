# RF-005: Gestionar Múltiples Colas

**Descripción:** El sistema debe gestionar cuatro tipos de cola independientes con diferentes características operacionales: tiempos promedio de atención, prioridades de asignación, y métricas específicas. Cada cola opera de forma autónoma pero coordinada para optimizar el flujo de atención.

**Prioridad:** Alta

**Actor Principal:** Sistema (automatizado)

## Precondiciones
- Sistema de colas inicializado
- Configuración de tipos de cola cargada
- Base de datos operativa

## Configuración de Colas

| Tipo | Display Name | Tiempo Promedio | Prioridad | Prefijo | Descripción |
|------|--------------|-----------------|-----------|---------|-------------|
| CAJA | Caja | 5 min | 1 | C | Transacciones básicas |
| PERSONAL_BANKER | Personal Banker | 15 min | 2 | P | Productos financieros |
| EMPRESAS | Empresas | 20 min | 3 | E | Clientes corporativos |
| GERENCIA | Gerencia | 30 min | 4 | G | Casos especiales |

## Reglas de Negocio Aplicables
- **RN-002:** Prioridad de colas para asignación
- **RN-005:** Formato de numeración por cola
- **RN-006:** Prefijos específicos por tipo
- **RN-010:** Cálculo de tiempo estimado por cola

## Criterios de Aceptación (Gherkin)

### Escenario 1: Consultar estado de cola específica
```gherkin
Given la cola CAJA tiene 8 tickets EN_ESPERA
And 2 tickets ATENDIENDO
And 15 tickets COMPLETADO hoy
When se consulta GET /api/admin/queues/CAJA
Then el sistema retorna HTTP 200 con JSON:
  {
    "queueType": "CAJA",
    "displayName": "Caja",
    "averageTimeMinutes": 5,
    "priority": 1,
    "prefix": "C",
    "ticketsWaiting": 8,
    "ticketsBeingServed": 2,
    "ticketsCompletedToday": 15,
    "estimatedWaitTime": 40,
    "lastUpdated": "2025-12-15T10:30:00Z"
  }
```

### Escenario 2: Estadísticas detalladas de cola
```gherkin
Given la cola PERSONAL_BANKER operó durante el día
When se consulta GET /api/admin/queues/PERSONAL_BANKER/stats
Then el sistema retorna métricas:
  {
    "queueType": "PERSONAL_BANKER",
    "todayStats": {
      "totalTickets": 45,
      "completedTickets": 38,
      "averageWaitTime": 22,
      "averageServiceTime": 18,
      "peakHour": "11:00-12:00",
      "currentWaitTime": 45
    },
    "advisorStats": {
      "totalAvailable": 3,
      "totalBusy": 2,
      "totalOffline": 0
    }
  }
```

### Escenario 3: Comparación entre colas
```gherkin
Given todas las colas están operativas
When se consulta GET /api/admin/queues
Then el sistema retorna array con todas las colas:
  [
    {
      "queueType": "GERENCIA",
      "ticketsWaiting": 2,
      "priority": 4,
      "estimatedWaitTime": 60
    },
    {
      "queueType": "EMPRESAS", 
      "ticketsWaiting": 5,
      "priority": 3,
      "estimatedWaitTime": 100
    },
    {
      "queueType": "PERSONAL_BANKER",
      "ticketsWaiting": 7,
      "priority": 2,
      "estimatedWaitTime": 105
    },
    {
      "queueType": "CAJA",
      "ticketsWaiting": 12,
      "priority": 1,
      "estimatedWaitTime": 60
    }
  ]
```

### Escenario 4: Distribución automática según prioridad
```gherkin
Given existen tickets en múltiples colas:
  | queueType      | ticketsWaiting |
  | CAJA           | 10             |
  | PERSONAL_BANKER| 5              |
  | GERENCIA       | 1              |
And hay 1 asesor disponible
When el sistema ejecuta asignación
Then el sistema asigna el ticket de GERENCIA (prioridad 4)
And los tickets de otras colas permanecen en espera
```

### Escenario 5: Alertas por cola crítica
```gherkin
Given la cola EMPRESAS tiene 16 tickets EN_ESPERA
When el sistema evalúa alertas (umbral = 15)
Then el sistema genera alerta:
  {
    "alertType": "COLA_CRITICA",
    "queueType": "EMPRESAS",
    "ticketsWaiting": 16,
    "threshold": 15,
    "estimatedWaitTime": 320,
    "recommendedAction": "Asignar más asesores a EMPRESAS"
  }
```

## Postcondiciones
- Métricas de cola actualizadas en tiempo real
- Alertas generadas si se superan umbrales
- Estadísticas históricas almacenadas
- Auditoría de consultas registrada

## Endpoints HTTP
- `GET /api/admin/queues` - Listar todas las colas
- `GET /api/admin/queues/{type}` - Estado de cola específica
- `GET /api/admin/queues/{type}/stats` - Estadísticas detalladas