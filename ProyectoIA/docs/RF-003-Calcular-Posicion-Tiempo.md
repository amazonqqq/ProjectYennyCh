# RF-003: Calcular Posición y Tiempo Estimado

**Descripción:** El sistema debe calcular en tiempo real la posición exacta del cliente en cola y estimar el tiempo de espera basado en la posición actual, tiempo promedio de atención por tipo de cola, y cantidad de ejecutivos disponibles. Los cálculos se actualizan automáticamente cuando cambia el estado de otros tickets.

**Prioridad:** Alta

**Actor Principal:** Sistema (automatizado)

## Precondiciones
- Ticket existe en el sistema
- Cola del tipo correspondiente está operativa
- Base de datos accesible para consultas

## Algoritmos de Cálculo

### Posición en Cola:
```
posición = COUNT(tickets EN_ESPERA con createdAt < ticket.createdAt) + 1
```

### Tiempo Estimado:
```
tiempoEstimado = posición × tiempoPromedioCola
```

### Tiempos Promedio por Cola:
- **CAJA:** 5 minutos
- **PERSONAL_BANKER:** 15 minutos  
- **EMPRESAS:** 20 minutos
- **GERENCIA:** 30 minutos

## Reglas de Negocio Aplicables
- **RN-003:** Orden FIFO dentro de cada cola
- **RN-010:** Fórmula de cálculo de tiempo estimado
- **RN-012:** Cambio a estado PROXIMO cuando posición ≤ 3

## Criterios de Aceptación (Gherkin)

### Escenario 1: Cálculo de posición para primer ticket en cola
```gherkin
Given la cola CAJA está vacía
When se crea un ticket para CAJA a las 10:00:00
Then el sistema calcula positionInQueue = 1
And estimatedWaitMinutes = 5
And el cálculo es: 1 × 5min = 5min
```

### Escenario 2: Cálculo con tickets existentes en cola
```gherkin
Given la cola PERSONAL_BANKER tiene 3 tickets EN_ESPERA:
  | numero | createdAt |
  | P01    | 09:00:00  |
  | P02    | 09:15:00  |
  | P03    | 09:30:00  |
When se crea un nuevo ticket P04 a las 09:45:00
Then el sistema calcula positionInQueue = 4
And estimatedWaitMinutes = 60
And el cálculo es: 4 × 15min = 60min
```

### Escenario 3: Recálculo automático cuando ticket anterior es atendido
```gherkin
Given el ticket P05 tiene positionInQueue = 3
And estimatedWaitMinutes = 45
When el ticket P02 (anterior en cola) cambia a estado ATENDIENDO
Then el sistema recalcula automáticamente P05
And nueva positionInQueue = 2
And nueva estimatedWaitMinutes = 30
```

### Escenario 4: Cambio automático a estado PROXIMO
```gherkin
Given el ticket E07 tiene positionInQueue = 4
When otros tickets son atendidos y E07 queda en posición 3
Then el sistema actualiza positionInQueue = 3
And el sistema cambia status = PROXIMO
And el sistema programa Mensaje 2 (pre-aviso)
```

### Escenario 5: Consulta de posición por endpoint
```gherkin
Given existe ticket con numero "G02" y positionInQueue = 2
When se consulta GET /api/tickets/G02/position
Then el sistema retorna HTTP 200 con JSON:
  {
    "numero": "G02",
    "positionInQueue": 2,
    "estimatedWaitMinutes": 60,
    "queueType": "GERENCIA",
    "status": "EN_ESPERA",
    "lastUpdated": "2025-12-15T10:30:00Z"
  }
```

## Postcondiciones
- Posición y tiempo actualizados en base de datos
- Estado cambiado a PROXIMO si posición ≤ 3
- Mensaje 2 programado si aplica cambio de estado
- Evento de auditoría registrado si hay cambios

## Endpoints HTTP
- `GET /api/tickets/{numero}/position` - Consultar posición actual