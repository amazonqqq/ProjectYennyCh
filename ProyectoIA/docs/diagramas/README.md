# Diagramas de Arquitectura - Sistema Ticketero

## Archivos Disponibles

### 1. `arquitectura-simple-ticketero.puml` ✅ RECOMENDADO
**Propósito:** Diagrama principal que cumple con Rule #1 - Simplicidad Verificable
- **Elementos:** 5 componentes principales
- **Tiempo de explicación:** ~2 minutos
- **Audiencia:** Desarrolladores, stakeholders, onboarding

**Componentes:**
1. **CloudFront** - Interfaz Web (entrega de contenido)
2. **ECS Fargate** - Aplicación Spring Boot (lógica de negocio)
3. **RDS PostgreSQL** - Base de Datos (persistencia)
4. **SQS** - Cola de Mensajes (asíncrono)
5. **Telegram API** - Notificaciones (externo)

**Flujo Principal:**
```
Usuario → CloudFront → ECS → RDS
                       ↓
                     SQS → Telegram
```

### 2. `arquitectura-aws-ticketero.puml` ⚠️ DETALLADO
**Propósito:** Diagrama técnico completo para arquitectos
- **Elementos:** 10+ componentes
- **Tiempo de explicación:** ~5-7 minutos
- **Audiencia:** Arquitectos, DevOps, implementación

**Componentes adicionales:**
- Application Load Balancer
- API Gateway
- ElastiCache Redis
- EventBridge
- CloudWatch/X-Ray
- VPC agrupación

## Uso Recomendado

### Para Presentaciones y Onboarding
Usar `arquitectura-simple-ticketero.puml`:
- Explica el 80% del valor en 2 minutos
- Fácil de entender para nuevos desarrolladores
- Cumple con principios de simplicidad

### Para Implementación Técnica
Usar `arquitectura-aws-ticketero.puml`:
- Detalles completos para DevOps
- Configuración de servicios AWS
- Consideraciones de red y seguridad

## Generación de Imágenes

Para generar las imágenes PNG desde PlantUML:

```bash
# Instalar PlantUML
npm install -g node-plantuml

# Generar diagramas
puml generate arquitectura-simple-ticketero.puml
puml generate arquitectura-aws-ticketero.puml
```

O usar herramientas online:
- [PlantUML Online](http://www.plantuml.com/plantuml/uml/)
- [PlantText](https://www.planttext.com/)

## Validación Rule #1

### ✅ Diagrama Simple Cumple:
- [x] Menos de 5 elementos principales
- [x] Explicable en 3 minutos
- [x] Comunica 80% del valor
- [x] No requiere documentación adicional

### ⚠️ Diagrama Detallado:
- [ ] Más de 10 elementos
- [ ] Requiere >5 minutos explicar
- [x] Útil para implementación técnica
- [ ] Necesita contexto adicional

## Actualización

**Responsable:** Arquitecto del proyecto  
**Frecuencia:** Al cambiar componentes principales  
**Criterio:** Mantener simplicidad del diagrama principal