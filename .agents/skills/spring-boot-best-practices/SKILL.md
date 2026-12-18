---
name: spring-boot-best-practices
description: >-
  Genera y extiende proyectos Spring Boot (APIs REST básicas y monolitos Spring
  Web con Thymeleaf + Tailwind CSS) siguiendo arquitectura en capas
  (controllers, services, repositories, models), DTOs basados en Java record,
  mappers explícitos, Java 25, Spring Boot 4.1.0+ y Maven Wrapper desde
  https://start.spring.io/. Activa esta skill siempre que el usuario pida crear
  una API básica en Spring Boot, crear un monolito con Spring Web, o crear,
  agregar o modificar cualquier entity, repository, service o controller de
  Spring.
---

# Spring Boot Best Practices

Guía operativa para inicializar proyectos Spring Boot desde Spring Initializr y construir o modificar módulos siguiendo una arquitectura en capas limpia, predecible y mantenible.

---

## 1. Inicialización de proyecto vía Spring Initializr

Cuando el usuario solicite crear un proyecto nuevo (API REST o monolito Spring Web), genera el proyecto con el servicio oficial `https://start.spring.io/`:

1. **Verificar versión de Spring Boot (`>= 4.1.0`)**:
   - Consulta los metadatos actuales en `https://start.spring.io/metadata/client` (cabecera `Accept: application/vnd.initializr.v2.2+json`) o la documentación oficial en `https://spring.io/projects/spring-boot` para elegir la última versión estable (GA, sin `-SNAPSHOT`) igual o superior a `4.1.0`.
2. **Parámetros obligatorios de generación**:
   - **Build tool**: Maven (`type=maven-project`)
   - **Packaging**: `jar` (`packaging=jar`)
   - **Java**: `25` (`javaVersion=25`)
   - **Spring Boot**: versión GA `>= 4.1.0` (`bootVersion=<version>`)
   - **GroupId**: `com.codistack.ollama.sb`
   - **Name y ArtifactId**: exactamente el mismo nombre que el directorio raíz del workspace actual (`{workspaceDirName}`)
   - **Package base**: `com.codistack.ollama.sb.{artifactId}.app`
     - *Sanitización para identificadores Java*: si `{artifactId}` contiene guiones (`-`), reemplázalos por `_` o elimínalos (por ejemplo `mi-app` -> `mi_app` o `miapp`) para producir un paquete Java válido.
   - **Configuración**: usar siempre `src/main/resources/application.properties` (nunca migrar a `application.yml` / `.yaml`).
3. **Dependencias base**:
   - **API REST / base obligatoria**: `web,validation,data-jpa,h2,devtools,actuator`
     - `web` — Spring Web MVC (`spring-boot-starter-webmvc` en Spring Boot 4)
     - `validation` — Bean Validation (`jakarta.validation`)
     - `data-jpa` — Spring Data JPA
     - `h2` — Base de datos embebida H2
     - `devtools` — Spring Boot DevTools (`runtime`, `optional=true`)
     - `actuator` — Spring Boot Actuator
   - **Monolito / interfaz web**: añadir además `thymeleaf` a `dependencies`.
4. **Plantilla de descarga**:
   ```powershell
   curl.exe -fsSL -o starter.zip "https://start.spring.io/starter.zip?type=maven-project&language=java&bootVersion=<GA>=4.1.0&groupId=com.codistack.ollama.sb&artifactId=<workspace>&name=<workspace>&packageName=com.codistack.ollama.sb.<sanitizedArtifactId>.app&packaging=jar&javaVersion=25&dependencies=web,validation,data-jpa,h2,devtools,actuator"
   ```
   Extrae el contenido directamente en la raíz del workspace y elimina `starter.zip`.
5. **Verificar Maven Wrapper**:
   - Confirma que existan `.mvn/wrapper/maven-wrapper.properties`, `./mvnw` y `./mvnw.cmd` en la raíz del repositorio. Si faltara alguno, regenera el wrapper con el plugin oficial de Maven Wrapper.

---

## 2. Arquitectura en capas y estructura de paquetes

Organiza el código bajo el paquete base `com.codistack.ollama.sb.{artifactId}.app` con estas carpetas:

```text
src/main/java/com/codistack/ollama/sb/<sanitizedArtifactId>/app/
├── <AppName>Application.java
├── controllers/      # Endpoints REST y controladores MVC (solo transporte y validación)
├── services/         # Lógica de negocio, transacciones y orquestación
├── repositories/     # Interfaces que extienden JpaRepository<Entity, ID>
└── models/           # Entidades JPA, DTOs (Java record) y clases Mapper
```

*(Si el módulo crece, puedes agrupar dentro de `models/` o en subpaquetes como `models/dto/` y `models/mappers/`, manteniendo siempre claras las cuatro capas raíz).*

Consulta [references/architecture-examples.md](./references/architecture-examples.md) para ver plantillas completas en Java 25 / Spring Boot 4 de cada capa.

### Reglas estrictas por capa

- **`controllers/`**:
  - Exponen únicamente endpoints REST (`@RestController`) o vistas MVC (`@Controller` en monolitos).
  - Validan la entrada con `@Valid` y anotaciones de Bean Validation.
  - Delegan toda la lógica a `services/` mediante inyección por constructor.
  - Devuelven exclusivamente DTOs (o nombres de vista con DTOs en `Model`); **nunca** exponen ni reciben entidades JPA directamente.
- **`services/`**:
  - Concentran las reglas de negocio y la demarcación transaccional (`@Transactional`).
  - Coordinan llamadas a uno o varios repositorios.
  - Convierten explícitamente entre entidades y DTOs delegando en una clase `Mapper`.
- **`repositories/`**:
  - Se definen únicamente como `interface` que extienden `JpaRepository<Entity, ID>`.
  - Solo contienen consultas derivadas o `@Query` necesarias para el dominio, sin lógica de negocio.
- **DTOs (`record`)**:
  - Declara todos los DTOs como `record` de Java (nunca `class`).
  - Usa **el mismo `record` DTO tanto para request como para response**.
  - **Excluye siempre** campos sensibles o de auditoría interna: `password`, `created_at`, `updated_at`, `create_at`, `update_at` (y sus variantes `createdAt`, `updatedAt`, `createAt`, `updateAt`).
- **Mappers explícitos**:
  - Crea una clase `Mapper` (p. ej. `@Component` inyectable en el servicio) que convierta explícitamente:
    - `entity -> dto` (`toDto`)
    - `dto -> entity` (`toEntity` y, para actualizaciones parciales/completas, `updateEntity`)
  - Evita exponer lógica de mapeo dentro de los controladores o dentro de la entidad JPA.

---

## 3. Interfaces web y monolitos (Thymeleaf + Tailwind CSS)

Cuando el proyecto o funcionalidad incluya interfaz web con Spring Web MVC:

1. Incluye la dependencia `thymeleaf` y utiliza **Tailwind CSS** para estilos.
2. Usa **HTML semántico** con etiquetas `<header>`, `<nav>`, `<main>` y `<footer>`.
3. Define un **layout reutilizable** con `header`, barra de navegación (`navbar`), contenido principal centrado (`max-w-* mx-auto`) y `footer`.
4. Estructura las plantillas bajo `src/main/resources/templates/`:
   ```text
   src/main/resources/templates/
   ├── layouts/
   │   └── base.html          # Layout principal reutilizable
   ├── fragments/
   │   ├── header.html        # <header> + <nav> compartido
   │   └── footer.html        # <footer> compartido
   └── <recurso>/
       └── *.html             # Vistas que insertan layouts/base.html
   ```
5. Consulta [references/thymeleaf-tailwind-layout.md](./references/thymeleaf-tailwind-layout.md) para ver la implementación de referencia de `layouts/base.html`, `fragments/header.html`, `fragments/footer.html` y una vista de ejemplo.

---

## 4. Ejecución local y verificación

- **Arranque local por defecto**: prefiere siempre el Maven Wrapper omitiendo tests para iterar rápido:
  - Unix / macOS / Git Bash: `./mvnw -DskipTests spring-boot:run`
  - Windows PowerShell / CMD: `.\mvnw.cmd -DskipTests spring-boot:run`
- **Validación antes de finalizar**: ejecuta la suite de pruebas y compilación con el wrapper:
  - `./mvnw test` o `.\mvnw.cmd test`
  - Verifica que el contexto Spring levante correctamente y que los endpoints/capas creadas tengan pruebas unitarias o web slice (`@WebMvcTest`).

---

## 5. Registro en `AGENTS.md`

Al inicializar un repositorio con esta skill o añadirla a un proyecto existente, asegúrate de registrar (o crear si `AGENTS.md` no existe en la raíz) las secciones:

- **`Available skills`**: nombre (`spring-boot-best-practices`), ruta (`.agents/skills/spring-boot-best-practices/SKILL.md`) y resumen breve.
- **`Skill trigger rules`**: regla explícita indicando activar `spring-boot-best-practices` cuando el usuario solicite crear una API básica en Spring Boot, un monolito con Spring Web, o crear/agregar/modificar un `entity`, `repository`, `service` o `controller` de Spring.
