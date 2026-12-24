# Club Náutico — Sistema de Gestión Web y API REST

Aplicación integral para la gestión operativa de un **Club Náutico**, desarrollada para facilitar a los trabajadores del club la administración de socios e inscripciones, la flota de embarcaciones y sus patrones, los alquileres de embarcaciones y la organización de actividades náuticas.

Proyecto desarrollado en el marco de la asignatura **Programación Web (2025/2026)** — Grupo **GM1-3**, Escuela Politécnica Superior de Córdoba (Universidad de Córdoba).

---

## Resumen del proyecto

El repositorio se divide en dos aplicaciones independientes construidas sobre **Java 17**, **Spring Boot 3.5.6**, **Spring JDBC** y **MySQL**, compartiendo el modelo de dominio, el esquema relacional y la capa de persistencia:

1. **Aplicación Web MVC ([`practica1/`](practica1/))**: Interfaz web completa basada en **Spring MVC** y **Thymeleaf**, con panel de control de métricas en tiempo real, formularios de alta/edición, validaciones de reglas de negocio y hojas de estilo personalizadas.
2. **API REST y Cliente Web ([`practica2/`](practica2/))**: Servicio RESTful en formato JSON con **45 endpoints** (`GET`, `POST`, `PUT`, `PATCH` y `DELETE`) que exponen de forma programática todos los recursos del club, junto con una aplicación cliente web interactiva ([`api-client.html`](practica2/src/main/resources/static/api-client.html)) para probar y depurar todas las peticiones.

Para consultar los diagramas de flujo de navegación y el mapa de rutas de la aplicación, véase [`DIAGRAMA_NAVEGACION.md`](DIAGRAMA_NAVEGACION.md).

---

## Tecnologías utilizadas

| Capa / Ámbito | Tecnologías |
| --- | --- |
| **Lenguaje y plataforma** | Java 17, Maven (incluye Maven Wrapper `mvnw` / `mvnw.cmd`) |
| **Framework backend** | Spring Boot 3.5.6 (`spring-boot-starter-web`, `spring-boot-starter-jdbc`, `spring-boot-devtools`) |
| **Vistas y cliente web** | Thymeleaf, HTML5, CSS3, JavaScript (Fetch API en `api-client.html`) |
| **Base de datos** | MySQL (`JdbcTemplate` con consultas SQL externalizadas en `sql.properties`) |
| **Control de versiones** | Git y GitHub |

---

## Estructura del repositorio

```text
pw2526-gm1-3/
├── README.md
├── DIAGRAMA_NAVEGACION.md
├── practica1/                                 # Aplicación Web MVC (Thymeleaf)
│   ├── pom.xml
│   ├── mvnw / mvnw.cmd
│   └── src/main/
│       ├── java/gm1_3/es/uco/pw/practica1/
│       │   ├── Practica1Application.java
│       │   ├── controller/                    # Home, Socios, Inscripciones, Embarcaciones,
│       │   │                                  # Patrones, Alquileres y Actividades
│       │   └── model/
│       │       ├── domain/                    # Socio, Inscripcion, Patron, Embarcacion,
│       │       │                              # Alquiler, Reserva y Viajan
│       │       └── repository/                # 6 repositorios Spring JDBC (RowMapper)
│       └── resources/
│           ├── application.properties
│           ├── ClubNautico.sql                # Script de creación de tablas MySQL
│           ├── sql.properties                 # Consultas SQL externalizadas
│           ├── static/css/styles.css
│           └── templates/                     # Vistas Thymeleaf organizadas por módulo
└── practica2/                                 # Servidor API REST + Cliente Web interactivo
    ├── pom.xml
    ├── mvnw / mvnw.cmd
    └── src/main/
        ├── java/gm1_3/es/uco/pw/practica1/
        │   ├── Practica1Application.java
        │   ├── controller/                    # SociosApiController, EmbarcacionesApiController,
        │   │                                  # PatronesApiController, AlquileresApiController,
        │   │                                  # ActividadesApiController (+ controladores base)
        │   └── model/
        │       ├── domain/                    # Modelo de dominio reutilizado
        │       └── repository/                # Repositorios JDBC reutilizados
        └── resources/
            ├── application.properties
            ├── ClubNautico.sql
            ├── sql.properties
            └── static/api-client.html         # Interfaz web interactiva para consumir la API
```

---

## Arquitectura y modelo de datos

El proyecto sigue una arquitectura en capas que desacopla la presentación (controladores MVC o REST), la lógica de negocio/validaciones y el acceso a datos:

- **Dominio (`model.domain`)**: 7 entidades Java documentadas con Javadoc (`Socio`, `Inscripcion`, `Patron`, `Embarcacion`, `Alquiler`, `Reserva`, `Viajan`).
- **Persistencia (`model.repository`)**: 6 repositorios anotados con `@Repository` que usan `JdbcTemplate` y cargan todas las sentencias SQL desde `sql.properties` mediante `@PropertySource`.

### Esquema relacional (`ClubNautico.sql`)

| Tabla | Clave primaria | Descripción y relaciones principales |
| --- | --- | --- |
| `INSCRIPCION` | `inscripcion_id` | Agrupa a uno o varios socios bajo una modalidad (`individual` o `familiar`), cuota anual y fecha de creación. |
| `SOCIO` | `dni` | Datos personales, fecha de alta, indicador de título de patrón (`titulo_patron`), titularidad (`es_titular`) y clave foránea a `INSCRIPCION`. |
| `PATRON` | `dni_patron` | Datos personales, fecha de expedición del título y tipo (`empleado` o `socio`). |
| `EMBARCACION` | `matricula` | Nombre único, tipo, plazas totales (incluyendo patrón), dimensiones (`eslora`, `manga`, `calado`) y referencia opcional al patrón asignado (`patron_id`). |
| `ALQUILER` | `alquiler_id` | Vincula una inscripción y una embarcación en un rango de fechas con plazas, precio total y el patrón previo (`patron_original_id`) para restaurarlo al concluir o cancelar el alquiler. |
| `VIAJAN` | `(dni, alquiler_id)` | Relación N:M entre `SOCIO` y `ALQUILER` que registra los socios acompañantes que viajan en un alquiler. |
| `RESERVA` | `reserva_id` | Reservas de actividades puntuales de un día realizadas por un socio sobre una embarcación con patrón, incluyendo propósito, plazas y precio. |

---

## Práctica 1 — Aplicación Web MVC (`practica1/`)

Aplicación web orientada a los trabajadores del club con un panel de inicio (`/`) que muestra métricas en tiempo real (socios, inscripciones, patrones, embarcaciones, alquileres y actividades) y acceso a todos los módulos funcionales:

### 1. Gestión de Socios e Inscripciones (`/socios`, `/inscripciones`)
- **Alta de socios e inscripciones**: Registro de socios validando DNI único y mayoría de edad para titulares, permitiendo crear una inscripción nueva o asociar el socio a una inscripción familiar existente.
- **Modalidades y cuotas automáticas**:
  - **Individual**: 1 socio adulto titular — **300 €/año**.
  - **Familiar**: titular adulto (**300 €**), segundo adulto/pareja (**+250 €**) e hijos/menores (**+100 €** cada uno), recalculando automáticamente la cuota ante cualquier alta, ampliación o baja.
- **Ampliación y conversión**: Conversión de inscripciones individuales a familiares e incorporación de nuevos miembros.
- **Título de patrón**: Actualización del perfil de un socio adulto para registrar la obtención del título de patrón de embarcación.
- **Consulta, edición y baja**: Listado general de socios, búsqueda por DNI, detalle de inscripciones con todos sus miembros, edición de datos y baja de socios con gestión de transferencia de titularidad cuando el socio dado de baja es titular de una inscripción familiar.

### 2. Gestión de Flota y Patrones (`/embarcaciones`, `/patrones`)
- **Alta de embarcaciones**: Registro con matrícula y nombre únicos, tipo (`Velero`, `Yate`, `Motonave`, `Catamarán`, `Lancha`), número de plazas y dimensiones (`eslora`, `manga`, `calado`).
- **Alta de patrones**: Registro de patrones empleados del club (o socios con título), verificando DNI único y mayoría de edad.
- **Asignación de patrones**: Asignación automática al dar de alta una embarcación si hay un patrón empleado disponible y asignación/sustitución manual liberando automáticamente al patrón anterior, garantizando exclusividad (un patrón por embarcación).
- **Consulta por tipo**: Listado completo de la flota y filtrado por tipo de embarcación indicando si tiene patrón asignado.

### 3. Alquiler de Embarcaciones (`/alquileres`)
- **Búsqueda de disponibilidad**: Consulta de embarcaciones libres sin solapamiento entre una fecha de inicio y una fecha de fin.
- **Creación de alquileres**: Habilitado únicamente para socios con título de patrón (el socio navega como patrón en lugar del empleado, almacenando el patrón original para restaurarlo al finalizar).
- **Reglas de temporada y tarifa**:
  - Temporada baja (**octubre–abril**): hasta **3 días**.
  - Temporada alta (**mayo–septiembre**): **1 semana (7 días)** o **2 semanas (14 días)**.
  - Tarifa de **20 € por persona y día**, comprobando disponibilidad y capacidad de la embarcación.
- **Gestión de viajeros y seguimiento**: Listado de alquileres futuros, alta/visualización/eliminación de socios viajeros asociados (`VIAJAN`) y finalización del alquiler con restauración del patrón original.

### 4. Organización de Actividades (`/actividades`)
- **Reserva de actividades de un día**: Cualquier socio mayor de edad puede reservar una embarcación con patrón empleado asignado para eventos de un único día indicando propósito, fecha futura y plazas.
- **Cálculo de plazas y precio**: Descuenta automáticamente la plaza ocupada por el patrón (`capacidad máxima = plazas - 1`) y aplica una tarifa fija de **40 € por persona**.
- **Listado y control de disponibilidad**: Consulta de actividades futuras y comprobación combinada de disponibilidad frente a otros alquileres y reservas en la fecha elegida.

---

## Práctica 2 — API REST y Cliente Web (`practica2/`)

Expone los recursos del club mediante controladores `@RestController` con respuestas JSON y códigos de estado HTTP semánticos (`200 OK`, `201 Created`, `204 No Content`, `400 Bad Request`, `404 Not Found`, `409 Conflict` y `422 Unprocessable Entity`).

### Referencia de endpoints (45 endpoints)

#### Socios e Inscripciones (`SociosApiController` — `/api`)

| Método | Ruta | Descripción |
| --- | --- | --- |
| `GET` | `/api/socios` | Lista todos los socios registrados. |
| `GET` | `/api/socios/{dni}` | Obtiene la información de un socio concreto por su DNI. |
| `POST` | `/api/socios` | Registra un nuevo socio mayor de edad creando su inscripción individual asociada (300 €). |
| `POST` | `/api/socios/familiar` | Registra un nuevo socio asociándolo a una inscripción familiar existente y recalcula la cuota. |
| `PATCH` | `/api/socios/{dni}` | Actualiza parcialmente los datos de un socio (excepto el DNI). |
| `DELETE` | `/api/socios/{dni}` | Elimina un socio gestionando la actualización de cuota, transferencia de titularidad o borrado de inscripción según el caso. |
| `GET` | `/api/inscripciones/individuales` | Lista todas las inscripciones de tipo individual. |
| `GET` | `/api/inscripciones/familiares` | Lista todas las inscripciones de tipo familiar. |
| `GET` | `/api/inscripciones/titular/{dni}` | Obtiene la inscripción asociada al DNI de un socio titular. |
| `POST` | `/api/inscripciones` | Crea una nueva inscripción junto con su socio titular. |
| `PUT` | `/api/inscripciones/{dniTitular}/convertir-familiar` | Convierte una inscripción individual en familiar. |
| `PATCH` | `/api/inscripciones/{dniTitular}/vincular-miembro` | Vincula un socio ya registrado a una inscripción familiar y actualiza cuotas. |
| `PATCH` | `/api/inscripciones/{dniTitular}/desvincular-miembro` | Desvincula a un miembro de una inscripción familiar sin borrar al socio (generándole una inscripción individual). |
| `DELETE` | `/api/inscripciones/titular/{dniTitular}` | Cancela una inscripción dado el DNI del titular, asignando inscripciones individuales a los miembros restantes si era familiar. |

#### Embarcaciones (`EmbarcacionesApiController` — `/api/embarcaciones`)

| Método | Ruta | Descripción |
| --- | --- | --- |
| `GET` | `/api/embarcaciones` | Lista todas las embarcaciones de la flota. |
| `GET` | `/api/embarcaciones/{matricula}` | Obtiene los datos de una embarcación por matrícula. |
| `GET` | `/api/embarcaciones/disponibles?desde=YYYY-MM-DD&hasta=YYYY-MM-DD` | Lista las embarcaciones disponibles (sin alquileres ni reservas) en un rango de fechas. |
| `GET` | `/api/embarcaciones/tipo/{tipo}` | Filtra las embarcaciones por su tipo. |
| `POST` | `/api/embarcaciones` | Da de alta una nueva embarcación validando matrícula y nombre únicos. |
| `PATCH` | `/api/embarcaciones/{matricula}` | Actualiza los campos de una embarcación (excepto la matrícula). |
| `PATCH` | `/api/embarcaciones/{matricula}/patron` | Vincula un patrón libre a la embarcación. |
| `PATCH` | `/api/embarcaciones/{matricula}/patron/desvincular` | Desvincula el patrón asignado a la embarcación. |
| `DELETE` | `/api/embarcaciones/{matricula}` | Elimina una embarcación si no tiene alquileres ni reservas asociadas. |

#### Patrones (`PatronesApiController` — `/api/patrones`)

| Método | Ruta | Descripción |
| --- | --- | --- |
| `GET` | `/api/patrones` | Lista todos los patrones registrados. |
| `GET` | `/api/patrones/{dniPatron}` | Obtiene la información de un patrón por su DNI. |
| `GET` | `/api/patrones/disponibles` | Lista los patrones empleados que no tienen embarcación asignada. |
| `POST` | `/api/patrones` | Registra un nuevo patrón sin embarcación asociada. |
| `PATCH` | `/api/patrones/{dniPatron}` | Actualiza los datos de un patrón (excepto el DNI). |
| `DELETE` | `/api/patrones/{dniPatron}` | Elimina un patrón si no está vinculado a ninguna embarcación. |

#### Alquileres (`AlquileresApiController` — `/api/alquileres`)

| Método | Ruta | Descripción |
| --- | --- | --- |
| `GET` | `/api/alquileres` | Lista todos los alquileres registrados. |
| `GET` | `/api/alquileres/futuros?fecha=YYYY-MM-DD` | Lista los alquileres con inicio a partir de la fecha indicada. |
| `GET` | `/api/alquileres/{id}` | Obtiene el detalle de un alquiler por su identificador. |
| `GET` | `/api/alquileres/disponibles?desde=YYYY-MM-DD&hasta=YYYY-MM-DD` | Devuelve las embarcaciones libres para alquilar en el rango solicitado. |
| `POST` | `/api/alquileres` | Crea un alquiler para un socio con título de patrón calculando el coste (20 €/persona/día). |
| `PATCH` | `/api/alquileres/{id}/vincular-socio` | Vincula un socio acompañante a un alquiler futuro actualizando plazas y precio. |
| `PATCH` | `/api/alquileres/{id}/desvincular-socio` | Desvincula un socio acompañante de un alquiler futuro actualizando plazas y precio. |
| `DELETE` | `/api/alquileres/{id}` | Cancela un alquiler futuro y restaura el patrón original de la embarcación. |

#### Actividades y Reservas (`ActividadesApiController` — `/api/actividades`)

| Método | Ruta | Descripción |
| --- | --- | --- |
| `GET` | `/api/actividades` | Lista todas las reservas de actividades. |
| `GET` | `/api/actividades/futuras?fecha=YYYY-MM-DD` | Lista las reservas futuras a partir de la fecha indicada. |
| `GET` | `/api/actividades/{id}` | Obtiene el detalle de una reserva por su identificador. |
| `GET` | `/api/actividades/disponibles?fecha=YYYY-MM-DD` *(o `?desde=...&hasta=...`)* | Lista embarcaciones con patrón asignado disponibles para actividades. |
| `POST` | `/api/actividades` | Crea una reserva de actividad para un socio mayor de edad (40 €/persona, capacidad `plazas - 1`). |
| `PATCH` | `/api/actividades/{id}/fecha` | Retrasa la fecha de una reserva futura si la embarcación está disponible. |
| `PATCH` | `/api/actividades/{id}` | Modifica el propósito y/o el número de plazas de una reserva futura recalculando su precio. |
| `DELETE` | `/api/actividades/{id}` | Cancela una reserva de actividad futura. |

### Cliente web interactivo de la API

El módulo `practica2` incluye una interfaz web en [`practica2/src/main/resources/static/api-client.html`](practica2/src/main/resources/static/api-client.html), organizada en 5 pestañas (**Socios**, **Alquileres**, **Actividades**, **Embarcaciones** y **Patrones**), que permite lanzar peticiones contra los 45 endpoints y visualizar en tiempo real tanto los códigos HTTP como las respuestas JSON de éxito y error.

---

## Configuración y ejecución local

### Prerrequisitos
- **Java JDK 17** o superior.
- Servidor **MySQL** accesible.
- **Maven** (opcional, ambos módulos incluyen Maven Wrapper `./mvnw` / `mvnw.cmd`).

### 1. Preparar la base de datos
1. Crear una base de datos en MySQL y ejecutar el script [`practica1/src/main/resources/ClubNautico.sql`](practica1/src/main/resources/ClubNautico.sql).
2. Asegurarse de incluir la columna `patron_original_id` en la tabla `ALQUILER` (empleada para restaurar el patrón original al finalizar o cancelar alquileres):
   ```sql
   ALTER TABLE ALQUILER ADD COLUMN patron_original_id VARCHAR(15);
   ```
3. Configurar los datos de conexión en `src/main/resources/application.properties` dentro del módulo que se vaya a ejecutar:
   ```properties
   spring.datasource.url=jdbc:mysql://<host>:3306/<nombre_bd>
   spring.datasource.username=<usuario>
   spring.datasource.password=<contraseña>
   ```

### 2. Ejecutar la aplicación web MVC (Práctica 1)
```bash
cd practica1
./mvnw spring-boot:run
```
Disponible en `http://localhost:8080/`.

### 3. Ejecutar la API REST y su cliente web (Práctica 2)
```bash
cd practica2
./mvnw spring-boot:run
```
- **Cliente web interactivo**: `http://localhost:8080/api-client.html`
- **Base de la API REST**: `http://localhost:8080/api/...`

---

## Equipo de desarrollo y contribuyentes

| Integrante | GitHub | Correo UCO | Principales áreas de contribución |
| --- | --- | --- | --- |
| **Sergio Sampedro Guerrero** | [@i22sagus](https://github.com/i22sagus) | `i22sagus@uco.es` | Configuración base del proyecto, módulo MVC de Socios e Inscripciones (cuotas, titularidad, altas/bajas y validaciones) y API REST de Socios e Inscripciones (`SociosApiController`). |
| **Francisco Arroyo Alcaide** | [@p02aralf](https://github.com/p02aralf) | `p02aralf@uco.es` | Diseño del esquema SQL (`ClubNautico.sql`), panel de inicio, diagrama de navegación, módulos MVC de Patrones y Alquileres (gestión de viajeros `VIAJAN`) y API REST de Alquileres (`AlquileresApiController`). |
| **Daniel Bermúdez Prieto** | [@DanielBermudezPrieto](https://github.com/DanielBermudezPrieto) | `i92beprd@uco.es` | Conectividad con base de datos, modelo de dominio, módulo MVC de Embarcaciones y asignación automática/manual de patrones, API REST de Patrones (`PatronesApiController`), mejoras en `EmbarcacionesApiController` y cliente API. |
| **Rafael Sánchez Molina** | [@RafaelSM2243](https://github.com/RafaelSM2243) | `i22samor@uco.es` | Estructura MVC/JDBC, documentación Javadoc, edición y borrado de socios, módulo MVC de Actividades/Reservas, API REST de Actividades (`ActividadesApiController`) y Embarcaciones, y creación del cliente web `api-client.html`. |

**Tutora del proyecto:** Aurora Ramírez ([@aramirez-uco](https://github.com/aramirez-uco))
