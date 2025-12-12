# RF-002: Enviar Notificaciones Automáticas vía Telegram

**Descripción:** El sistema debe enviar automáticamente tres tipos de mensajes vía Telegram Bot para mantener informado al cliente sobre el progreso de su ticket. Los mensajes se programan al crear el ticket y se ejecutan según eventos específicos: confirmación inmediata, pre-aviso cuando quedan 3 turnos, y notificación de turno activo al asignar asesor.

**Prioridad:** Alta

**Actor Principal:** Sistema (automatizado)

## Precondiciones
- Ticket creado con teléfono válido
- Telegram Bot configurado y activo
- Cliente tiene cuenta de Telegram

## Modelo de Datos (Entidad Mensaje)
- **id:** BIGSERIAL (primary key)
- **ticket_id:** BIGINT (foreign key a ticket)
- **plantilla:** String (totem_ticket_creado, totem_proximo_turno, totem_es_tu_turno)
- **estadoEnvio:** Enum (PENDIENTE, ENVIADO, FALLIDO)
- **fechaProgramada:** Timestamp
- **fechaEnvio:** Timestamp (nullable)
- **telegramMessageId:** String (nullable, retornado por Telegram API)
- **intentos:** Integer (contador de reintentos, default 0)

## Plantillas de Mensajes

### 1. totem_ticket_creado:
```
✅ <b>Ticket Creado</b>

Tu número de turno: <b>{numero}</b>
Posición en cola: <b>#{posicion}</b>
Tiempo estimado: <b>{tiempo} minutos</b>

Te notificaremos cuando estés próximo.
```

### 2. totem_proximo_turno:
```
⏰ <b>¡Pronto será tu turno!</b>

Turno: <b>{numero}</b>
Faltan aproximadamente 3 turnos.

Por favor, acércate a la sucursal.
```

### 3. totem_es_tu_turno:
```
🔔 <b>¡ES TU TURNO {numero}!</b>

Dirígete al módulo: <b>{modulo}</b>
Asesor: <b>{nombreAsesor}</b>
```

## Reglas de Negocio Aplicables
- **RN-007:** 3 reintentos automáticos
- **RN-008:** Backoff exponencial (30s, 60s, 120s)
- **RN-011:** Auditoría de envíos

## Criterios de Aceptación (Gherkin)

### Escenario 1: Envío exitoso del Mensaje 1 (confirmación)
```gherkin
Given existe un ticket con numero "C05" y telefono "+56912345678"
And el ticket fue creado hace menos de 1 minuto
When el sistema ejecuta el scheduler de mensajes
Then el sistema envía mensaje con plantilla "totem_ticket_creado"
And el mensaje contiene:
  | Campo    | Valor |
  | numero   | C05   |
  | posicion | 5     |
  | tiempo   | 25    |
And el sistema actualiza el mensaje con estadoEnvio = ENVIADO
And el sistema almacena telegramMessageId retornado por API
And el sistema registra auditoría "MENSAJE_ENVIADO"
```

### Escenario 2: Envío exitoso del Mensaje 2 (pre-aviso)
```gherkin
Given existe un ticket con numero "P03" en estado PROXIMO
And el ticket tiene positionInQueue = 3
When el sistema detecta que positionInQueue <= 3
Then el sistema programa mensaje con plantilla "totem_proximo_turno"
And el sistema envía el mensaje inmediatamente
And el mensaje contiene texto "Faltan aproximadamente 3 turnos"
And estadoEnvio = ENVIADO
```

### Escenario 3: Envío exitoso del Mensaje 3 (turno activo)
```gherkin
Given existe un ticket asignado al asesor "Juan Pérez" en módulo 2
And el ticket cambió a estado ATENDIENDO
When el sistema detecta la asignación
Then el sistema envía mensaje con plantilla "totem_es_tu_turno"
And el mensaje contiene:
  | Campo       | Valor      |
  | numero      | E01        |
  | modulo      | 2          |
  | nombreAsesor| Juan Pérez |
And estadoEnvio = ENVIADO
```

### Escenario 4: Fallo de red en primer intento, éxito en segundo
```gherkin
Given existe un mensaje PENDIENTE con intentos = 0
When el sistema intenta enviar y Telegram API retorna error 500
Then el sistema actualiza intentos = 1
And estadoEnvio permanece PENDIENTE
And el sistema programa reintento en 30 segundos
When el sistema reintenta después de 30 segundos
And Telegram API retorna éxito
Then estadoEnvio = ENVIADO
And fechaEnvio = timestamp actual
```

### Escenario 5: 3 reintentos fallidos → estado FALLIDO
```gherkin
Given existe un mensaje con intentos = 3
And todos los intentos anteriores fallaron
When el sistema intenta el 4to envío
And Telegram API retorna error
Then el sistema actualiza estadoEnvio = FALLIDO
And intentos = 4
And el sistema NO programa más reintentos
And el sistema registra auditoría "MENSAJE_FALLIDO"
```

### Escenario 6: Backoff exponencial entre reintentos
```gherkin
Given un mensaje falló en el primer intento a las 10:00:00
When el sistema programa el primer reintento
Then el reintento se programa para las 10:00:30 (30 segundos después)
When el primer reintento falla a las 10:00:30
Then el segundo reintento se programa para las 10:01:30 (60 segundos después)
When el segundo reintento falla a las 10:01:30
Then el tercer reintento se programa para las 10:03:30 (120 segundos después)
```

### Escenario 7: Cliente sin teléfono, no se programan mensajes
```gherkin
Given un ticket fue creado sin proporcionar teléfono
When el sistema procesa el ticket
Then el sistema NO crea registros en tabla Mensaje
And el sistema NO programa ningún envío
And el ticket funciona normalmente sin notificaciones
```

## Postcondiciones
- Mensaje insertado en BD con estado según resultado
- telegram_message_id almacenado si éxito
- Intentos incrementado en cada reintento
- Auditoría registrada

## Endpoints HTTP
- Ninguno (proceso interno automatizado por scheduler)