# Decisiones técnicas y despliegue local

## Solución

El sistema separa la interfaz, las reglas de negocio y la persistencia. React consume una API REST protegida con JWT; Spring Boot aplica permisos y reglas por rol; PostgreSQL conserva ventas, usuarios y auditorías.

```mermaid
flowchart LR
    U[Usuario] --> F[React + Vite]
    F -->|JWT / REST| B[Spring Boot]
    B --> S[Security y validaciones]
    B --> V[Servicios de negocio]
    V --> R[Repositorios JPA]
    R --> P[(PostgreSQL)]
```

## Arquitectura del backend

El flujo principal es `Controller → Service → Repository → PostgreSQL`. Los controladores reciben DTO(se usan records con anotaciones de Validation) y delegan a los servicios que se encargan de la logica del negocio: transacciones, permisos y cambios de estado; los repositorios encapsulan consultas. Las entidades JPA no se exponen directamente: los mappers hacen la conversion de Pojo a Dto para la API.

Se usaron tambien Specifications de Sring Data Jpa para poder crear de manera sencilla consultas dinamicas.

Las projections son interfaces pequeñas que declaran únicamente las columnas necesarias para una consulta. Spring Data construye su implementación automáticamente a partir del resultado. Se utilizan en reportes y resúmenes para evitar cargar entidades completas cuando solo se requieren pocos campos para mostrar como: una fecha, una cantidad y un monto.

## Estructura principal de carpetas

```text
.
├── backend/
│   └── src/
│       ├── main/
│       │   ├── java/com/miguelAngel/backend/
│       │   │   ├── common/       # Clases base y respuestas compartidas
│       │   │   ├── config/       # Configuración de seguridad y JPA
│       │   │   ├── exception/    # Excepciones y manejo global de errores
│       │   │   ├── reporte/      # Consultas y resúmenes de ventas
│       │   │   ├── security/     # Autenticación, autorización y JWT
│       │   │   ├── usuario/      # Gestión de usuarios y equipos
│       │   │   └── venta/        # Ventas, filtros, mapeos y auditoría
│       │   └── resources/        # Configuración, esquema y datos iniciales
│       └── test/                  # Pruebas organizadas por dominio
├── frontend/
│   └── src/
│       ├── api/                   # Cliente HTTP y tipos comunes de la API
│       ├── app/                   # Router, tema y configuración global
│       ├── auth/                  # Sesión, login y rutas protegidas
│       ├── features/              # Módulos de ventas, usuarios, reportes y auditoría
│       ├── layouts/               # Estructuras visuales compartidas
│       └── shared/                # Utilidades y páginas reutilizables
├── docs/                          # Decisiones y documentación técnica
└── compose.yaml                   # Orquestación del entorno local
```

Se eligio una organización por dominio o funcionalidad en vez del tradicional service,controller,repository ya que esto facilita la separacion de responsabilidades, reduce el acoplamiento entre módulos y permite que cada funcionalidad crezca sin concentrar todos los controladores, servicios, páginas o componentes en carpetas globales.

## Ventas y catálogos

Por simplicidad decicdi mantener la entidad de ventas tal y como se requeria en el documento. Los planes se controlan mediante `PlanVenta`: las opciones son: Sin plan e Internet de 50, 100, 150, 200, 300, 400, 500 y 600 Mbps. `SIN_PLAN` solo puede ser plan actual y el nuevo debe ser diferente. La base conserva la etiqueta como snapshot para que una venta histórica no cambie si el catálogo evoluciona. Una tabla de planes sería apropiada cuando existan precios, vigencias y administración dinámica.

Se fijo un solo producto `FIJA_HOGAR`, que es asignado por el backend y el frontend solo lo muestra. No se creó una tabla de productos sin reglas ni casos de uso reales.

El monto permanece manual porque la prueba no entrega una tarifa oficial y una misma velocidad podría tener promociones. Se valida que sea positivo y tenga hasta dos decimales.

El código de llamada es responsabilidad del backend y sigue `CALL-XXXXXXXXXXXX`, con doce caracteres. La restricción `UNIQUE` de PostgreSQL es la garantía final. Los seeds se crean con el mismo formato.

## Seguridad y auditoría

El login entrega un JWT con el rol. Spring Security protege los endpoints y los servicios vuelven a limitar el acceso a los datos: un agente ve sus ventas, backoffice procesa pendientes y un supervisor ve únicamente a sus agentes.

Se agrego la entidad de venta auditoria para poder mostrar el perfil de admin en uso. Cada aprobación o rechazo crea una auditoría dentro de la misma transacción que actualiza la venta. Guarda la transición, el operador, la fecha y el motivo. La consulta global es de solo lectura y exclusiva para `ADMIN`, porque contiene trazabilidad de todos los equipos.

## Base de datos y seeds

`schema.sql` crea tablas, restricciones e índices con operaciones idempotentes. `data.sql` inserta cuatro usuarios, siete ventas y cinco auditorías mediante `ON CONFLICT` y `NOT EXISTS`. Puede ejecutarse en cada inicio sin duplicar información. Lo ideal seria usar flyway para las migraciones y control de versiones de la base de datos pero me limite a lo que pedia la prueba.

## Despliegue local

Existen dos caminos documentados en el [README principal](../README.md):

1. **Docker Compose:** levanta PostgreSQL 16, Java 21 y el frontend compilado con un solo comando. Usa una red privada, espera el healthcheck de la base y conserva los datos en un volumen. Publica frontend `5173`, API `8080` y PostgreSQL `5433` para no interferir con una instalación local en `5432`.
2. **Manual:** requiere Java 21, Node.js 22 y PostgreSQL 14 o superior. Spring Boot aplica esquema y seeds al iniciar y Vite sirve el frontend en `5173`.

Hay valores predeterminados exclusivamente para evaluación local.
