# RF-001: Crear Ticket Digital

**Descripción:** El sistema debe permitir al cliente crear un ticket digital para ser atendido en sucursal, ingresando su identificación nacional (RUT/ID), número de teléfono y seleccionando el tipo de atención requerida. El sistema generará un número único de ticket, calculará la posición actual en cola y el tiempo estimado de espera basado en datos reales de la operación.

**Prioridad:** Alta

**Actor Principal:** Cliente

## Precondiciones
- Terminal de autoservicio disponible y funcional
- Sistema de gestión de colas operativo
- Conexión a base de datos activa

## Modelo de Datos (Campos del Ticket)
- **codigoReferencia:** UUID único (ej: "a1b2c3d4-e5f6-7g8h-9i0j-k1l2m3n4o5p6")
- **numero:** String formato específico por cola (ej: "C01", "P15", "E03", "G02")
- **nationalId:** String, identificación nacional del cliente
- **telefono:** String, número de teléfono para Telegram
- **branchOffice:** String, nombre de la sucursal
- **queueType:** Enum (CAJA, PERSONAL_BANKER, EMPRESAS, GERENCIA)
- **status:** Enum (EN_ESPERA, PROXIMO, ATENDIENDO, COMPLETADO, CANCELADO, NO_ATENDIDO)
- **positionInQueue:** Integer, posición actual en cola (calculada en tiempo real)
- **estimatedWaitMinutes:** Integer, minutos estimados de espera
- **createdAt:** Timestamp, fecha/hora de creación
- **assignedAdvisor:** Relación a entidad Advisor (null inicialmente)
- **assignedModuleNumber:** Integer 1-5 (null inicialmente)

## Reglas de Negocio Aplicables
- **RN-001:** Un cliente solo puede tener 1 ticket activo a la vez
- **RN-005:** Número de ticket formato: [Prefijo][Número secuencial 01-99]
- **RN-006:** Prefijos por cola: C=Caja, P=Personal Banker, E=Empresas, G=Gerencia
- **RN-010:** Cálculo de tiempo estimado: posiciónEnCola × tiempoPromedioCola

## Criterios de Aceptación (Gherkin)

### Escenario 1: Creación exitosa de ticket para cola de Caja
```gherkin
Given el cliente con nationalId "12345678-9" no tiene tickets activos
And el terminal está en pantalla de selección de servicio
When el cliente ingresa:
  | Campo        | Valor           |
  | nationalId   | 12345678-9      |
  | telefono     | +56912345678    |
  | branchOffice | Sucursal Centro |
  | queueType    | CAJA            |
Then el sistema genera un ticket con:
  | Campo                 | Valor Esperado                    |
  | codigoReferencia      | UUID válido                       |
  | numero                | "C[01-99]"                        |
  | status                | EN_ESPERA                         |
  | positionInQueue       | Número > 0                        |
  | estimatedWaitMinutes  | positionInQueue × 5               |
  | assignedAdvisor       | null                              |
  | assignedModuleNumber  | null                              |
And el sistema almacena el ticket en base de datos
And el sistema programa 3 mensajes de Telegram
And el sistema retorna HTTP 201 con JSON:
  {
    "identificador": "a1b2c3d4-e5f6-7g8h-9i0j-k1l2m3n4o5p6",
    "numero": "C01",
    "positionInQueue": 5,
    "estimatedWaitMinutes": 25,
    "queueType": "CAJA"
  }
```

### Escenario 2: Error - Cliente ya tiene ticket activo
```gherkin
Given el cliente con nationalId "12345678-9" tiene un ticket activo:
  | numero | status     | queueType      |
  | P05    | EN_ESPERA  | PERSONAL_BANKER|
When el cliente intenta crear un nuevo ticket con queueType CAJA
Then el sistema rechaza la creación
And el sistema retorna HTTP 409 Conflict con JSON:
  {
    "error": "TICKET_ACTIVO_EXISTENTE",
    "mensaje": "Ya tienes un ticket activo: P05",
    "ticketActivo": {
      "numero": "P05",
      "positionInQueue": 3,
      "estimatedWaitMinutes": 45
    }
  }
And el sistema NO crea un nuevo ticket
```

### Escenario 3: Validación - RUT/ID inválido
```gherkin
Given el terminal está en pantalla de ingreso de datos
When el cliente ingresa nationalId vacío
Then el sistema retorna HTTP 400 Bad Request con JSON:
  {
    "error": "VALIDACION_FALLIDA",
    "campos": {
      "nationalId": "El RUT/ID es obligatorio"
    }
  }
And el sistema NO crea el ticket
```

### Escenario 4: Validación - Teléfono en formato inválido
```gherkin
Given el terminal está en pantalla de ingreso de datos
When el cliente ingresa telefono "123"
Then el sistema retorna HTTP 400 Bad Request
And el mensaje de error especifica formato requerido "+56XXXXXXXXX"
```

### Escenario 5: Cálculo de posición - Primera persona en cola
```gherkin
Given la cola de tipo PERSONAL_BANKER está vacía
When el cliente crea un ticket para PERSONAL_BANKER
Then el sistema calcula positionInQueue = 1
And estimatedWaitMinutes = 15
And el número de ticket es "P01"
```

### Escenario 6: Cálculo de posición - Cola con tickets existentes
```gherkin
Given la cola de tipo EMPRESAS tiene 4 tickets EN_ESPERA
When el cliente crea un nuevo ticket para EMPRESAS
Then el sistema calcula positionInQueue = 5
And estimatedWaitMinutes = 100
And el cálculo es: 5 × 20min = 100min
```

### Escenario 7: Creación sin teléfono (cliente no quiere notificaciones)
```gherkin
Given el cliente no proporciona número de teléfono
When el cliente crea un ticket
Then el sistema crea el ticket exitosamente
And el sistema NO programa mensajes de Telegram
```

## Postcondiciones
- Ticket almacenado en base de datos con estado EN_ESPERA
- 3 mensajes programados (si hay teléfono)
- Evento de auditoría registrado: "TICKET_CREADO"

## Endpoints HTTP
- `POST /api/tickets` - Crear nuevo ticket