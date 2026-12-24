# Diagrama de Flujo de Navegación y Arquitectura — Club Náutico

## Vista General del Sistema

### Aplicación Web MVC (`practica1/`)

```mermaid
graph TD
    A["HOME<br/>/"] -->|Navegar| B["SOCIOS<br/>/socios"]
    A -->|Navegar| C["EMBARCACIONES<br/>/embarcaciones"]
    A -->|Navegar| D["ALQUILERES<br/>/alquileres"]
    A -->|Navegar| E["ACTIVIDADES<br/>/actividades"]
    A -->|Navegar| F["PATRONES<br/>/patrones"]
    A -->|Navegar| G["INSCRIPCIONES<br/>/inscripciones"]
```

---

## 1. Módulo de SOCIOS — Flujo Completo

```mermaid
graph TD
    A["Listado Socios<br/>/socios"] -->|Buscar por DNI| B["Buscar Socio<br/>/socios/buscar"]
    A -->|Inscribir nuevo| C["Seleccionar Tipo<br/>/socios/inscribir"]

    C -->|Crear nueva| D["Nueva Inscripción<br/>/socios/inscribir/nueva-inscripcion"]
    C -->|Usar existente| E["Seleccionar Existente<br/>/socios/inscribir/seleccionar-inscripcion"]

    D -->|POST: Guardar tipo| F["Formulario Datos Socio<br/>/socios/inscribir/con-inscripcion"]
    E -->|Seleccionar| F

    F -->|POST /socios/inscribir/guardar| G["Socio Registrado"]
    G -->|Volver| A

    A -->|Editar| H["Editar Socio<br/>/socios/{dni}/editar"]
    H -->|POST Guardar| A

    A -->|Dar de baja| J["Confirmar Borrado<br/>/socios/{dni}/borrar"]
    J -->|POST Borrar| A

    A -->|Título de patrón| I["Título de Patrón<br/>/socios/{dni}/titulo"]
    I -->|POST Guardar| A
```

### Flujo de Inscripción Detallado

```mermaid
sequenceDiagram
    participant User as Usuario
    participant Web as Navegador
    participant Server as Servidor MVC
    participant DB as MySQL

    User->>Web: Click en Inscribir Nuevo Socio
    Web->>Server: GET /socios/inscribir
    Server->>Web: Mostrar opciones (Nueva / Existente)

    alt Nueva Inscripción
        User->>Web: Click en Nueva Inscripción
        Web->>Server: GET /socios/inscribir/nueva-inscripcion
        Server->>Web: Mostrar formulario de inscripción
        User->>Web: Seleccionar tipo (individual/familiar)
        Web->>Server: POST /socios/inscribir/nueva-inscripcion
        Server->>DB: Crear inscripción
        Server->>Web: Mostrar formulario de datos del socio
    else Usar Inscripción Existente
        User->>Web: Click en Usar Existente
        Web->>Server: GET /socios/inscribir/seleccionar-inscripcion
        Server->>DB: Listar inscripciones disponibles
        Server->>Web: Mostrar listado de inscripciones
        User->>Web: Seleccionar inscripción
        Web->>Server: GET /socios/inscribir/con-inscripcion
    end

    Server->>Web: Mostrar formulario socio
    User->>Web: Rellenar datos personales
    Web->>Server: POST /socios/inscribir/guardar
    Server->>DB: Validar DNI/edad, crear socio y recalcular cuota
    Server->>Web: Redirigir a listado
    Web->>User: Mostrar lista actualizada
```

---

## 2. Módulo de EMBARCACIONES — Flujo Completo

```mermaid
graph TD
    A["Listado Embarcaciones<br/>/embarcaciones"] -->|Filtrar por tipo| B["Filtrar por Tipo<br/>/embarcaciones/filtrar-tipo"]
    A -->|Registrar nueva| C["Nueva Embarcación<br/>/embarcaciones/nueva"]
    A -->|Asignar patrón| D["Asignar Patrón<br/>/embarcaciones/{matricula}/asignar-patron"]

    C -->|POST /embarcaciones/alta| A
    D -->|POST /embarcaciones/api/embarcaciones/asociar-patron| A
    B -->|Mostrar resultados| B
    B -->|Volver| A
```

---

## 3. Módulo de ALQUILERES — Flujo Completo

```mermaid
graph TD
    A["Listado Alquileres<br/>/alquileres"] -->|Nueva reserva| B["Nueva Reserva<br/>/alquileres/nueva-reserva"]
    A -->|Consultar libres| C["Buscar Disponibles<br/>/alquileres/buscar-disponibles"]

    C -->|GET resultados| D["Resultados Disponibilidad<br/>/alquileres/buscar-disponibles-resultados"]
    D -->|Seleccionar| B

    B -->|POST /alquileres/alquilar| A

    A -->|Gestionar viajeros| H["Lista de Viajeros<br/>/alquileres/mostrar-viajeros"]
    H -->|Añadir viajero| G["Añadir Viajero<br/>/alquileres/anadir-viajero"]
    G -->|POST Guardar| H
    H -->|Eliminar viajero| I["POST /alquileres/eliminar-viajero"]
    I -->|Actualizar| H

    A -->|Finalizar alquiler| J["POST /alquileres/finalizar"]
    J -->|Restaurar patrón original| A
```

### Flujo de Alquiler Detallado

```mermaid
sequenceDiagram
    participant User as Usuario
    participant Web as Navegador
    participant Server as AlquileresController
    participant DB as MySQL

    User->>Web: Buscar embarcaciones disponibles
    Web->>Server: GET /alquileres/buscar-disponibles-resultados
    Server->>DB: Consultar flota y alquileres activos
    Server->>Web: Mostrar embarcaciones libres

    User->>Web: Seleccionar socio patrón, embarcación, fechas y plazas
    Web->>Server: POST /alquileres/alquilar
    Server->>DB: Validar temporada/capacidad, guardar patrón original y crear alquiler
    Server->>Web: Redirigir a listado de alquileres

    loop Gestión de viajeros acompañantes
        User->>Web: Añadir viajero
        Web->>Server: GET /alquileres/anadir-viajero
        Server->>Web: Mostrar socios disponibles
        User->>Web: Seleccionar socio
        Web->>Server: POST /alquileres/anadir-viajero
        Server->>DB: Insertar en tabla VIAJAN
        Server->>Web: Actualizar vista de viajeros
    end

    User->>Web: Finalizar alquiler
    Web->>Server: POST /alquileres/finalizar
    Server->>DB: Restaurar patrón original y eliminar alquiler
    Server->>Web: Redirigir a listado
```

---

## 4. Módulo de ACTIVIDADES — Flujo Completo

```mermaid
graph TD
    A["Listado Actividades<br/>/actividades"] -->|Crear nueva| B["Nueva Actividad<br/>/actividades/nueva-reserva"]

    B -->|Consultar embarcaciones| C["POST /actividades/api/embarcaciones-disponibles"]
    C -->|Retorna| D["Embarcaciones libres con Patrón"]

    D -->|Seleccionar y rellenar| E["Formulario de Reserva"]
    E -->|POST /actividades/api/actividades/reservar| F["Validación de negocio"]

    F -->|Validaciones:<br/>- Socio existe y es mayor de edad<br/>- Embarcación con patrón asignado<br/>- Disponible en fecha futura<br/>- Capacidad plazas - 1| G{¿Válida?}

    G -->|Error| H["Mostrar Error"]
    H -->|Corregir| E

    G -->|OK| I["Reserva Creada (40 €/persona)"]
    I -->|Volver| A
```

---

## 5. Módulo de PATRONES — Flujo Completo

```mermaid
graph TD
    A["Listado Patrones<br/>/patrones"] -->|Registrar nuevo| B["Nuevo Patrón<br/>/patrones/nuevo"]
    B -->|POST /patrones/guardar| A
```

---

## 6. Módulo de INSCRIPCIONES — Flujo Completo

```mermaid
graph TD
    A["Listado Inscripciones<br/>/inscripciones"] -->|Ver detalles| B["Detalle Inscripción<br/>/inscripciones/{id}"]
    A -->|Ampliar| C["Ampliar Inscripción<br/>/inscripciones/{id}/ampliar"]
    B -->|Convertir individual a familiar| D["POST /inscripciones/{id}/convertir-familiar"]

    D -->|Actualizar tipo y cuota| B
    C -->|POST Guardar| A
```

---

## Mapeo de Rutas MVC (`practica1/`)

| Módulo | Ruta | Método | Descripción |
| --- | --- | --- | --- |
| **HOME** | `/` | `GET` | Panel principal y métricas generales |
| **SOCIOS** | `/socios` | `GET` | Listar todos los socios |
| | `/socios/buscar` | `GET` | Buscar socio por DNI |
| | `/socios/{dni}/titulo` | `GET` / `POST` | Gestionar título de patrón del socio |
| | `/socios/{dni}/editar` | `GET` / `POST` | Editar datos personales del socio |
| | `/socios/{dni}/borrar` | `GET` / `POST` | Confirmar y ejecutar baja de socio |
| | `/api/socios` | `GET` | Listado auxiliar de socios en JSON |
| | `/api/socios/{dni}` | `GET` | Consulta auxiliar de socio por DNI en JSON |
| **INSCRIPCIONES** | `/inscripciones` | `GET` | Listar inscripciones |
| | `/inscripciones/{id}` | `GET` | Ver detalle de inscripción y miembros |
| | `/socios/inscribir` | `GET` | Seleccionar nueva inscripción o existente |
| | `/socios/inscribir/nueva-inscripcion` | `GET` / `POST` | Crear nueva inscripción |
| | `/socios/inscribir/seleccionar-inscripcion` | `GET` | Seleccionar inscripción existente |
| | `/socios/inscribir/con-inscripcion` | `GET` | Formulario de datos del nuevo socio |
| | `/socios/inscribir/guardar` | `POST` | Guardar socio y recalcular cuota |
| | `/inscripciones/{id}/ampliar` | `GET` / `POST` | Ampliar inscripción a familiar |
| | `/inscripciones/{id}/convertir-familiar` | `POST` | Convertir inscripción individual en familiar |
| | `/api/inscripciones` | `GET` | Listado auxiliar de inscripciones en JSON |
| **EMBARCACIONES** | `/embarcaciones` | `GET` | Listar embarcaciones |
| | `/embarcaciones/nueva` | `GET` | Formulario de alta de embarcación |
| | `/embarcaciones/alta` | `POST` | Registrar nueva embarcación |
| | `/embarcaciones/filtrar-tipo` | `GET` | Filtrar embarcaciones por tipo |
| | `/embarcaciones/{matricula}/asignar-patron` | `GET` | Formulario para asignar/sustituir patrón |
| | `/embarcaciones/api/embarcaciones/asociar-patron` | `POST` | Asociar patrón a una embarcación |
| | `/embarcaciones/api/embarcaciones/tipo/{tipo}` | `GET` | Consulta auxiliar de flota por tipo en JSON |
| **PATRONES** | `/patrones` | `GET` | Listar patrones |
| | `/patrones/nuevo` | `GET` | Formulario de alta de patrón |
| | `/patrones/guardar` | `POST` | Guardar nuevo patrón |
| | `/patrones/api` | `GET` | Listado auxiliar de patrones en JSON |
| **ALQUILERES** | `/alquileres` | `GET` | Listar alquileres futuros |
| | `/alquileres/buscar-disponibles` | `GET` | Formulario de búsqueda de disponibilidad |
| | `/alquileres/buscar-disponibles-resultados` | `GET` | Resultados de embarcaciones disponibles |
| | `/alquileres/nueva-reserva` | `GET` | Formulario de nuevo alquiler |
| | `/alquileres/alquilar` | `POST` | Crear reserva de alquiler |
| | `/alquileres/anadir-viajero` | `GET` / `POST` | Añadir socio viajero al alquiler |
| | `/alquileres/mostrar-viajeros` | `GET` | Ver viajeros de un alquiler |
| | `/alquileres/eliminar-viajero` | `POST` | Eliminar viajero del alquiler |
| | `/alquileres/finalizar` | `POST` | Finalizar alquiler y restaurar patrón original |
| **ACTIVIDADES** | `/actividades` | `GET` | Listar actividades futuras |
| | `/actividades/nueva-reserva` | `GET` | Formulario de reserva de actividad |
| | `/actividades/api/embarcaciones-disponibles` | `POST` | Consultar embarcaciones con patrón libres |
| | `/actividades/api/actividades/reservar` | `POST` | Crear reserva de actividad |

---

## 7. Arquitectura de la API REST (`practica2/`)

En el segundo módulo, los recursos se exponen mediante controladores `@RestController` con intercambio JSON y una interfaz cliente web estática (`/api-client.html`) que permite probar los 45 endpoints:

```mermaid
graph TD
    Client["Cliente Web (/api-client.html)<br/>o Cliente HTTP externo"] -->|HTTP JSON<br/>GET / POST / PUT / PATCH / DELETE| API

    subgraph API["Controladores REST (practica2)"]
        S["SociosApiController<br/>/api/socios · /api/inscripciones"]
        E["EmbarcacionesApiController<br/>/api/embarcaciones"]
        P["PatronesApiController<br/>/api/patrones"]
        AL["AlquileresApiController<br/>/api/alquileres"]
        AC["ActividadesApiController<br/>/api/actividades"]
    end

    S --> REPO["Repositorios Spring JDBC<br/>(sql.properties)"]
    E --> REPO
    P --> REPO
    AL --> REPO
    AC --> REPO
    REPO -->|SQL| DB["Base de Datos MySQL"]
```

---

## Entidades Relacionadas

```mermaid
graph LR
    Socio["Socio"]
    Inscripcion["Inscripción"]
    Embarcacion["Embarcación"]
    Patron["Patrón"]
    Alquiler["Alquiler"]
    Reserva["Reserva"]
    Viajan["Viajan"]

    Socio -->|pertenece a| Inscripcion
    Inscripcion -->|agrupa| Socio

    Embarcacion -->|tiene asignado| Patron
    Patron -->|conduce| Embarcacion

    Inscripcion -->|asociada a| Alquiler
    Embarcacion -->|se alquila en| Alquiler
    Socio -->|viaja en| Viajan
    Alquiler -->|registra| Viajan

    Socio -->|reserva| Reserva
    Embarcacion -->|reservada en| Reserva
```

---

## Flujo de Datos Principal (MVC)

```mermaid
graph TD
    A["Usuario"]
    B["Interfaz Web (Thymeleaf)"]
    C["Controladores (Spring MVC)"]
    D["Repositorios (Spring JDBC + sql.properties)"]
    E["Base de Datos MySQL"]

    A -->|Interactúa| B
    B -->|HTTP Request| C
    C -->|Validaciones y lógica| D
    D -->|Consultas SQL| E
    E -->|ResultSet / RowMapper| D
    D -->|Dominio| C
    C -->|Model| B
    B -->|HTML| A
```

---

## Validaciones Principales

### Socios e Inscripciones
- DNI único en el sistema y verificación de mayoría de edad (18+) para titulares.
- Modalidades `individual` (300 €/año) y `familiar` (300 € titular + 250 € adulto adicional + 100 € por menor), con recálculo automático.
- Transferencia automática de titularidad en inscripciones familiares cuando el titular se da de baja y existe otro adulto.

### Embarcaciones y Patrones
- Matrícula y nombre de embarcación únicos; dimensiones y plazas positivas.
- Patrón único por embarcación, validando DNI único, mayoría de edad y fecha de título posterior a la fecha de nacimiento.
- Restricción de borrado si una embarcación tiene alquileres/reservas o si un patrón está asignado a una embarcación.

### Alquileres
- Exclusivos para socios con título de patrón; control de disponibilidad sin solapamiento.
- Reglas de temporada (hasta 3 días en octubre–abril; 7 o 14 días en mayo–septiembre) y tarifa de 20 €/persona/día.
- Gestión de acompañantes (`VIAJAN`) y restauración automática del patrón original al finalizar o cancelar.

### Actividades (Reservas)
- Socio existente y mayor de edad; embarcación con patrón asignado y disponible en fecha futura.
- Capacidad útil descontando al patrón (`plazas - 1`) y tarifa de 40 €/persona.
- En la API REST, solo se pueden modificar o cancelar reservas futuras y los aplazamientos exigen disponibilidad en la nueva fecha posterior.

---

## Notas Técnicas

- **Framework**: Spring Boot 3.5.6 (Java 17)
- **Vistas MVC**: Thymeleaf (`src/main/resources/templates/`)
- **Cliente API**: HTML/CSS/JavaScript con Fetch API (`practica2/src/main/resources/static/api-client.html`)
- **Persistencia**: MySQL con `JdbcTemplate` y consultas externalizadas en `sql.properties`
