# Diagrama de Flujo de Navegación - Club Náutico

## Vista General del Sistema

```mermaid
graph TD
    A["🏠 HOME<br/>/"] -->|Navegar| B["📋 SOCIOS<br/>/socios"]
    A -->|Navegar| C["⛵ EMBARCACIONES<br/>/embarcaciones"]
    A -->|Navegar| D["🚤 ALQUILERES<br/>/alquileres"]
    A -->|Navegar| E["📅 ACTIVIDADES<br/>/actividades"]
    A -->|Navegar| F["🧑‍⚓ PATRONES<br/>/patrones"]
    A -->|Navegar| G["📝 INSCRIPCIONES<br/>/inscripciones"]
```

---

## 1. Módulo de SOCIOS - Flujo Completo

```mermaid
graph TD
    A["📋 Listado Socios<br/>/socios"] -->|Ver detalles| B["📄 Detalle Socio"]
    A -->|Inscribir nuevo| C["🔄 Seleccionar Tipo<br/>/socios/inscribir"]
    
    C -->|Crear nueva| D["📝 Nueva Inscripción<br/>/socios/inscribir/nueva-inscripcion"]
    C -->|Usar existente| E["✅ Seleccionar Existente<br/>/socios/inscribir/seleccionar-inscripcion"]
    
    D -->|POST: Guardar tipo| F["📋 Formulario Datos Socio<br/>/socios/inscribir/con-inscripcion"]
    E -->|Seleccionar| F
    
    F -->|POST: Guardar socio| G["✅ Socio Registrado"]
    G -->|Volver| A
    
    A -->|Editar| H["✏️ Editar Socio"]
    H -->|Guardar| A
    
    A -->|Ver título patrón| I["🎓 Título de Patrón<br/>/socios/{dni}/titulo"]
```

### Flujo de Inscripción Detallado

```mermaid
sequenceDiagram
    participant User as Usuario
    participant Web as Navegador
    participant Server as Servidor
    participant DB as BD

    User->>Web: Click: Inscribir Nuevo Socio
    Web->>Server: GET /socios/inscribir
    Server->>Web: Mostrar opciones (Nueva/Existente)
    
    alt Nueva Inscripción
        User->>Web: Click: Nueva Inscripción
        Web->>Server: GET /socios/inscribir/nueva-inscripcion
        Server->>Web: Mostrar formulario
        User->>Web: Rellenar tipo y cuota
        Web->>Server: POST /socios/inscribir/nueva-inscripcion
        Server->>DB: Crear inscripción
        Server->>Web: Redirect con inscripcionId
    else Usar Existente
        User->>Web: Click: Usar Existente
        Web->>Server: GET /socios/inscribir/seleccionar-inscripcion
        Server->>DB: Listar inscripciones
        Server->>Web: Mostrar lista
        User->>Web: Seleccionar inscripción
        Web->>Server: GET /socios/inscribir/con-inscripcion?id=X
    end
    
    Server->>Web: Mostrar formulario socio
    User->>Web: Rellenar datos del socio
    Web->>Server: POST /socios/inscribir/guardar
    Server->>DB: Crear socio
    Server->>Web: Redirigir a lista
    Web->>User: Mostrar lista actualizada
```

---

## 2. Módulo de EMBARCACIONES - Flujo Completo

```mermaid
graph TD
    A["⛵ Listado Embarcaciones<br/>/embarcaciones"] -->|Filtrar por tipo| B["🔍 Filtrar Tipo<br/>/embarcaciones/filtrar-tipo"]
    A -->|Registrar nueva| C["➕ Nueva Embarcación<br/>/embarcaciones/nueva"]
    A -->|Asignar patrón| D["🧑‍⚓ Asignar Patrón<br/>/embarcaciones/{matricula}/asignar-patron"]
    
    C -->|POST: Crear| A
    D -->|POST: Guardar| A
    B -->|Mostrar resultados| B
    B -->|Volver| A
```

---

## 3. Módulo de ALQUILERES - Flujo Completo

```mermaid
graph TD
    A["🚤 Listado Alquileres<br/>/alquileres"] -->|Nueva reserva| B["📅 Nueva Reserva<br/>/alquileres/nueva-reserva"]
    
    B -->|Buscar disponibles| C["🔍 Buscar Disponibles<br/>/alquileres/buscar-disponibles"]
    C -->|GET resultados| D["📊 Resultados<br/>/alquileres/buscar-disponibles-resultados"]
    D -->|Seleccionar| E["📝 Formulario Alquiler<br/>/alquileres/nueva-reserva"]
    
    E -->|POST: Alquilar| F["🛣️ Gestionar Viajeros"]
    
    F -->|Añadir viajero| G["➕ Añadir Viajero<br/>/alquileres/anadir-viajero"]
    G -->|POST: Guardar| H["👥 Lista de Viajeros<br/>/alquileres/mostrar-viajeros"]
    H -->|Ver detalles| H
    H -->|Eliminar viajero| I["❌ POST: Eliminar"]
    I -->|Actualizar| H
    
    H -->|Finalizar| J["✅ POST: Finalizar<br/>/alquileres/finalizar-alquiler"]
    J -->|Guardar| A
    
    A -->|Volver| A
```

### Flujo de Alquiler Detallado

```mermaid
sequenceDiagram
    participant User as Usuario
    participant Web as Navegador
    participant API as API REST
    participant DB as BD

    User->>Web: Click: Nueva Reserva
    Web->>API: GET /alquileres/nueva-reserva
    API->>Web: Mostrar formulario búsqueda
    
    User->>Web: Buscar embarcaciones
    Web->>API: POST /alquileres/buscar-disponibles-resultados
    API->>DB: Buscar disponibles
    API->>Web: Mostrar embarcaciones
    
    User->>Web: Seleccionar embarcación y viajeros
    Web->>API: POST /alquileres/alquilar
    API->>DB: Crear alquiler
    API->>Web: Redirigir a gestión viajeros
    
    loop Añadir viajeros
        User->>Web: Click: Añadir viajero
        Web->>API: GET /alquileres/anadir-viajero
        API->>Web: Mostrar formulario
        User->>Web: Rellenar datos
        Web->>API: POST /alquileres/anadir-viajero
        API->>DB: Guardar viajero
        API->>Web: Actualizar lista
    end
    
    User->>Web: Click: Finalizar
    Web->>API: POST /alquileres/finalizar-alquiler
    API->>DB: Finalizar alquiler
    API->>Web: Redirigir a listado
```

---

## 4. Módulo de ACTIVIDADES - Flujo Completo

```mermaid
graph TD
    A["📅 Listado Actividades<br/>/actividades"] -->|Crear nueva| B["➕ Nueva Actividad<br/>/actividades/nueva-reserva"]
    
    B -->|Buscar embarcaciones| C["🔍 API: Embarcaciones<br/>POST /actividades/api/embarcaciones-disponibles"]
    C -->|Retorna| D["📊 Embarcaciones<br/>con Patrón"]
    
    D -->|Seleccionar| E["📝 Rellenar Formulario"]
    E -->|POST: Reservar| F["🔄 API: Validar<br/>POST /actividades/api/actividades/reservar"]
    
    F -->|Validaciones:<br/>- Socio existe<br/>- Mayor de edad<br/>- Embarcación existe<br/>- Tiene patrón<br/>- Disponible<br/>- Capacidad OK| G{¿Válida?}
    
    G -->|❌ Error| H["⚠️ Mostrar Error"]
    H -->|Reintentar| E
    
    G -->|✅ OK| I["✅ Reserva Creada"]
    I -->|Volver| A
    
    A -->|Filtrar futuras| A
```

---

## 5. Módulo de PATRONES - Flujo Completo

```mermaid
graph TD
    A["🧑‍⚓ Listado Patrones<br/>/patrones"] -->|Registrar nuevo| B["➕ Nuevo Patrón<br/>/patrones/nueva"]
    
    B -->|POST: Crear| A
    A -->|Volver| A
```

---

## 6. Módulo de INSCRIPCIONES - Flujo Completo

```mermaid
graph TD
    A["📝 Listado Inscripciones<br/>/inscripciones"] -->|Ver detalles| B["📄 Detalle Inscripción<br/>/inscripciones/{id}/detalle"]
    A -->|Ampliar| C["➕ Ampliar Inscripción<br/>/inscripciones/{id}/ampliar"]
    
    B -->|Mostrar socios| B
    
    C -->|POST: Guardar| A
```

---

## Mapeo de Rutas y Métodos HTTP

| Módulo | Ruta | Método | Descripción |
|--------|------|--------|-------------|
| **HOME** | `/` | GET | Página principal |
| **SOCIOS** | `/socios` | GET | Listar socios |
| | `/socios/inscribir` | GET | Seleccionar tipo inscripción |
| | `/socios/inscribir/nueva-inscripcion` | GET/POST | Crear nueva inscripción |
| | `/socios/inscribir/seleccionar-inscripcion` | GET | Seleccionar existente |
| | `/socios/inscribir/con-inscripcion` | GET | Formulario datos socio |
| | `/socios/inscribir/guardar` | POST | Guardar nuevo socio |
| | `/socios/{dni}/titulo` | GET | Títulos de patrón |
| | `/inscripciones/{id}/ampliar` | GET/POST | Ampliar inscripción |
| **EMBARCACIONES** | `/embarcaciones` | GET | Listar embarcaciones |
| | `/embarcaciones/nueva` | GET | Formulario nueva |
| | `/embarcaciones/filtrar-tipo` | GET | Filtrar por tipo |
| | `/embarcaciones/{matricula}/asignar-patron` | GET/POST | Asignar patrón |
| **ALQUILERES** | `/alquileres` | GET | Listar alquileres |
| | `/alquileres/nueva-reserva` | GET/POST | Nueva reserva |
| | `/alquileres/buscar-disponibles` | GET | Búsqueda |
| | `/alquileres/buscar-disponibles-resultados` | GET | Resultados |
| | `/alquileres/alquilar` | POST | Crear alquiler |
| | `/alquileres/anadir-viajero` | GET/POST | Gestión viajeros |
| | `/alquileres/mostrar-viajeros` | GET | Ver viajeros |
| | `/alquileres/eliminar-viajero` | POST | Eliminar viajero |
| | `/alquileres/finalizar-alquiler` | POST | Finalizar |
| **ACTIVIDADES** | `/actividades` | GET | Listar actividades |
| | `/actividades/nueva-reserva` | GET | Nueva actividad |
| | `/actividades/api/embarcaciones-disponibles` | POST | API - Embarcaciones |
| | `/actividades/api/actividades/reservar` | POST | API - Reservar |
| **PATRONES** | `/patrones` | GET | Listar patrones |
| | `/patrones/nueva` | GET/POST | Nuevo patrón |
| **INSCRIPCIONES** | `/inscripciones` | GET | Listar inscripciones |
| | `/inscripciones/{id}/detalle` | GET | Detalles |
| | `/inscripciones/{id}/ampliar` | GET/POST | Ampliar |

---

## Entidades Relacionadas

```mermaid
graph LR
    Socio["👤 Socio"]
    Inscripcion["📝 Inscripción"]
    Embarcacion["⛵ Embarcación"]
    Patron["🧑‍⚓ Patrón"]
    Alquiler["🚤 Alquiler"]
    Reserva["📅 Reserva"]
    Viajero["🧳 Viajero"]
    
    Socio -->|pertenece| Inscripcion
    Inscripcion -->|múltiples| Socio
    
    Embarcacion -->|tiene| Patron
    Patron -->|conduce| Embarcacion
    
    Socio -->|realiza| Alquiler
    Embarcacion -->|se alquila| Alquiler
    Alquiler -->|tiene| Viajero
    
    Socio -->|reserva| Reserva
    Embarcacion -->|reservada| Reserva
    Patron -->|dirige| Reserva
```

---

## Flujo de Datos Principal

```mermaid
graph TD
    A["🌐 USUARIO"]
    B["📱 INTERFAZ WEB<br/>Thymeleaf"]
    C["🔧 CONTROLADORES<br/>Spring MVC"]
    D["📊 SERVICIOS/REPOSITORIOS<br/>Lógica de Negocio"]
    E["🗄️ BD MySQL<br/>ClubNautico"]
    
    A -->|Interactúa| B
    B -->|HTTP Request| C
    C -->|Lógica| D
    D -->|SQL| E
    E -->|Datos| D
    D -->|Model| C
    C -->|Render| B
    B -->|HTML| A
```

---

## Validaciones Principales

### En SOCIOS:
- ✅ Tipo de inscripción: "individual" o "familiar"
- ✅ Inscripciones individuales: máx 1 socio
- ✅ Inscripciones familiares: múltiples socios

### En ALQUILERES:
- ✅ Buscar disponibles por fechas
- ✅ Validar capacidad de la embarcación
- ✅ Validar duración del alquiler
- ✅ Gestión de viajeros adicionales

### En ACTIVIDADES:
- ✅ Socio existe y es mayor de edad
- ✅ Embarcación tiene patrón asignado
- ✅ Disponibilidad en fecha
- ✅ Plazas suficientes (descontando 1 para patrón)
- ✅ Fecha no anterior a hoy

---

## Notas de Implementación

- **Framework**: Spring Boot
- **Templating**: Thymeleaf (templates en `/resources/templates/`)
- **BD**: MySQL (oraclepr.uco.es)

