# RF-007: Panel de Monitoreo para Supervisor

**Descripción:** El sistema debe proveer un dashboard web en tiempo real para supervisores que muestre métricas operacionales, estado de colas y asesores, tiempos promedio de atención, y alertas de situaciones críticas. La información se actualiza automáticamente cada 5 segundos sin intervención del usuario.

**Prioridad:** Alta

**Actor Principal:** Supervisor

## Precondiciones
- Usuario autenticado con rol de supervisor
- Sistema de métricas operativo
- Conexión a base de datos activa

## Componentes del Dashboard
1. Resumen general de tickets por estado
2. Estado detallado de cada cola
3. Estado y disponibilidad de asesores
4. Métricas de tiempo promedio
5. Alertas y notificaciones críticas
6. Gráficos de tendencias en tiempo real

## Reglas de Negocio Aplicables
- **RN-013:** Estados de asesor para monitoreo
- Umbral de alerta: >15 tickets en espera por cola
- Actualización automática cada 5 segundos

## Criterios de Aceptación (Gherkin)

### Escenario 1: Dashboard principal con resumen general
```gherkin
Given el supervisor accede al dashboard
When se carga GET /api/admin/dashboard
Then el sistema retorna HTTP 200 con JSON:
  {
    "timestamp": "2025-12-15T10:30:00Z",
    "summary": {
      "totalTicketsToday": 127,
      "ticketsWaiting": 23,
      "ticketsBeingServed": 8,
      "ticketsCompleted": 96,
      "averageWaitTime": 18,
      "peakHour": "11:00-12:00"
    },
    "queues": [
      {
        "type": "GERENCIA",
        "waiting": 1,
        "serving": 1,
        "avgWaitTime": 25,
        "status": "NORMAL"
      },
      {
        "type": "EMPRESAS",
        "waiting": 6,
        "serving": 2,
        "avgWaitTime": 35,
        "status": "NORMAL"
      },
      {
        "type": "PERSONAL_BANKER",
        "waiting": 8,
        "serving": 3,
        "avgWaitTime": 22,
        "status": "NORMAL"
      },
      {
        "type": "CAJA",
        "waiting": 8,
        "serving": 2,
        "avgWaitTime": 15,
        "status": "NORMAL"
      }
    ],
    "alerts": []
  }
```

### Escenario 2: Estado detallado de asesores
```gherkin
Given existen 8 asesores configurados en el sistema
When se consulta GET /api/admin/advisors
Then el sistema retorna:
  {
    "totalAdvisors": 8,
    "available": 3,
    "busy": 4,
    "offline": 1,
    "advisors": [
      {
        "id": 1,
        "name": "Juan Pérez",
        "status": "BUSY",
        "moduleNumber": 1,
        "currentTicket": "C05",
        "serviceStartTime": "2025-12-15T10:15:00Z",
        "ticketsServedToday": 12
      },
      {
        "id": 2,
        "name": "Ana López",
        "status": "AVAILABLE",
        "moduleNumber": 2,
        "currentTicket": null,
        "lastServiceEnd": "2025-12-15T10:25:00Z",
        "ticketsServedToday": 8
      }
    ]
  }
```

### Escenario 3: Métricas y estadísticas operacionales
```gherkin
Given el sistema ha operado durante el día
When se consulta GET /api/admin/summary
Then el sistema retorna métricas detalladas:
  {
    "date": "2025-12-15",
    "operationalMetrics": {
      "totalTicketsCreated": 127,
      "completionRate": 75.6,
      "averageServiceTime": 12.5,
      "averageWaitTime": 18.2,
      "peakHours": ["11:00-12:00", "14:00-15:00"],
      "efficiency": 82.3
    },
    "queueMetrics": {
      "CAJA": {
        "totalTickets": 65,
        "avgServiceTime": 6.2,
        "avgWaitTime": 12.1
      },
      "PERSONAL_BANKER": {
        "totalTickets": 35,
        "avgServiceTime": 16.8,
        "avgWaitTime": 22.5
      },
      "EMPRESAS": {
        "totalTickets": 20,
        "avgServiceTime": 18.5,
        "avgWaitTime": 28.3
      },
      "GERENCIA": {
        "totalTickets": 7,
        "avgServiceTime": 25.2,
        "avgWaitTime": 15.0
      }
    }
  }
```

### Escenario 4: Alerta por cola crítica
```gherkin
Given la cola EMPRESAS tiene 16 tickets EN_ESPERA
And el umbral de alerta es 15 tickets
When el sistema evalúa alertas cada 5 segundos
Then el dashboard muestra alerta:
  {
    "alerts": [
      {
        "id": "ALERT_001",
        "type": "COLA_CRITICA",
        "severity": "HIGH",
        "queueType": "EMPRESAS",
        "message": "Cola EMPRESAS crítica: 16 tickets esperando",
        "ticketsWaiting": 16,
        "estimatedWaitTime": 320,
        "recommendation": "Asignar más asesores a cola EMPRESAS",
        "timestamp": "2025-12-15T10:30:15Z"
      }
    ]
  }
And el sistema envía notificación al supervisor
```

### Escenario 5: Actualización automática cada 5 segundos
```gherkin
Given el dashboard está abierto en el navegador
When transcurren 5 segundos desde la última actualización
Then el sistema ejecuta automáticamente:
  - GET /api/admin/dashboard (datos generales)
  - GET /api/admin/advisors (estado asesores)
  - Evaluación de alertas
And actualiza la interfaz sin recargar la página
And muestra timestamp de última actualización
```

### Escenario 6: Cambio manual de estado de asesor
```gherkin
Given el asesor "Carlos Ruiz" tiene status AVAILABLE
When el supervisor cambia su estado a OFFLINE via dashboard
Then el sistema ejecuta PUT /api/admin/advisors/3/status
With body: {"status": "OFFLINE", "reason": "Almuerzo"}
And el sistema actualiza advisor.status = OFFLINE
And el asesor NO recibe nuevas asignaciones
And el dashboard refleja el cambio inmediatamente
```

## Postcondiciones
- Dashboard actualizado con información en tiempo real
- Alertas generadas y notificadas si aplica
- Cambios de estado de asesores aplicados
- Métricas históricas almacenadas
- Auditoría de acciones supervisoras registrada

## Endpoints HTTP
- `GET /api/admin/dashboard` - Dashboard principal
- `GET /api/admin/summary` - Resumen y métricas
- `GET /api/admin/advisors` - Estado de asesores
- `PUT /api/admin/advisors/{id}/status` - Cambiar estado asesor