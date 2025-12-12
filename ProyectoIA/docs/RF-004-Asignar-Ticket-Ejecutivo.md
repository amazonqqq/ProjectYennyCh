# RF-004: Asignar Ticket a Ejecutivo Automáticamente

**Descripción:** El sistema debe asignar automáticamente el siguiente ticket en cola cuando un ejecutivo se libere, considerando prioridad de colas, balanceo de carga entre ejecutivos, y orden FIFO dentro de cada cola. La asignación es completamente automática sin intervención manual.

**Prioridad:** Alta

**Actor Principal:** Sistema (automatizado)

## Precondiciones
- Existe al menos un asesor con status AVAILABLE
- Existe al menos un ticket en estado EN_ESPERA o PROXIMO
- Sistema de asignación activo

## Modelo de Datos (Entidad Advisor)
- **id:** BIGSERIAL (primary key)
- **name:** String, nombre completo del asesor
- **email:** String, correo electrónico
- **status:** Enum (AVAILABLE, BUSY, OFFLINE)
- **moduleNumber:** Integer (1-5), número del módulo asignado
- **assignedTicketsCount:** Integer, contador de tickets asignados hoy

## Algoritmo de Asignación
1. Filtrar asesores con status = AVAILABLE
2. Seleccionar asesor con menor assignedTicketsCount
3. Buscar ticket con mayor prioridad de cola (GERENCIA > EMPRESAS > PERSONAL_BANKER > CAJA)
4. Dentro de la cola seleccionada, tomar el más antiguo (FIFO)
5. Asignar ticket al asesor seleccionado

## Reglas de Negocio Aplicables
- **RN-002:** Prioridad de colas (GERENCIA=4, EMPRESAS=3, PERSONAL_BANKER=2, CAJA=1)
- **RN-003:** Orden FIFO dentro de cada cola
- **RN-004:** Balanceo de carga entre asesores
- **RN-013:** Solo asesores AVAILABLE reciben asignaciones

## Criterios de Aceptación (Gherkin)

### Escenario 1: Asignación básica con un asesor disponible
```gherkin
Given existe asesor "Juan Pérez" con status AVAILABLE en módulo 1
And assignedTicketsCount = 5
And existe ticket C03 en estado EN_ESPERA desde hace 10 minutos
When el sistema ejecuta el proceso de asignación
Then el sistema asigna C03 a "Juan Pérez"
And ticket.status = ATENDIENDO
And ticket.assignedAdvisor = "Juan Pérez"
And ticket.assignedModuleNumber = 1
And asesor.status = BUSY
And asesor.assignedTicketsCount = 6
```

### Escenario 2: Balanceo de carga - seleccionar asesor con menos tickets
```gherkin
Given existen asesores disponibles:
  | nombre     | moduleNumber | assignedTicketsCount |
  | Ana López  | 2            | 8                    |
  | Carlos Ruiz| 3            | 5                    |
And existe ticket P05 en estado PROXIMO
When el sistema ejecuta asignación
Then el sistema selecciona "Carlos Ruiz" (menor count)
And asigna P05 a módulo 3
And Carlos.assignedTicketsCount = 6
```

### Escenario 3: Prioridad de colas - GERENCIA antes que CAJA
```gherkin
Given existe asesor disponible "María Silva"
And existen tickets en espera:
  | numero | queueType | createdAt |
  | C10    | CAJA      | 09:00:00  |
  | G01    | GERENCIA  | 09:30:00  |
When el sistema ejecuta asignación
Then el sistema asigna G01 (mayor prioridad)
And C10 permanece EN_ESPERA
```

### Escenario 4: FIFO dentro de misma cola
```gherkin
Given existe asesor disponible
And existen tickets EMPRESAS:
  | numero | createdAt |
  | E05    | 08:45:00  |
  | E06    | 09:15:00  |
  | E07    | 09:30:00  |
When el sistema ejecuta asignación
Then el sistema asigna E05 (más antiguo)
And E06, E07 permanecen en cola
```

### Escenario 5: No hay asesores disponibles
```gherkin
Given todos los asesores tienen status BUSY o OFFLINE
And existen tickets EN_ESPERA
When el sistema ejecuta asignación
Then el sistema NO asigna ningún ticket
And todos los tickets permanecen EN_ESPERA
And el sistema registra evento "NO_ASESORES_DISPONIBLES"
```

### Escenario 6: Envío automático de Mensaje 3 al asignar
```gherkin
Given ticket P08 es asignado a "Roberto Díaz" en módulo 4
When la asignación se completa
Then el sistema programa Mensaje 3 con plantilla "totem_es_tu_turno"
And el mensaje contiene:
  | campo       | valor        |
  | numero      | P08          |
  | modulo      | 4            |
  | nombreAsesor| Roberto Díaz |
```

### Escenario 7: Liberación automática de asesor al completar ticket
```gherkin
Given asesor "Luis Torres" tiene status BUSY atendiendo ticket E02
When el ticket E02 cambia a status COMPLETADO
Then el sistema actualiza asesor.status = AVAILABLE
And el sistema ejecuta nueva asignación automáticamente
```

## Postcondiciones
- Ticket asignado con estado ATENDIENDO
- Asesor marcado como BUSY
- Contador assignedTicketsCount incrementado
- Mensaje 3 programado para envío
- Auditoría registrada: "TICKET_ASIGNADO"

## Endpoints HTTP
- Ninguno (proceso automático interno)