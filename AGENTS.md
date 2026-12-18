---
description: Guías del repositorio, contexto actual de la aplicación, arquitectura, comandos y reglas de flujo de trabajo para agentes en ollama-web-v1.
---

# AGENTS.md — `ollama-web-v1`

Guía de referencia y contexto operativo para agentes de codificación y colaboradores que trabajen en este repositorio.

---

## 1. Contexto actual de la aplicación

`ollama-web-v1` es una aplicación web REST construida con **Spring Boot `4.0.6`**, **Java `25`** y **Spring AI `2.0.3`**, integrada con un servidor local de **Ollama** mediante `ChatClient`.

### Estado funcional actual (Fase 1 completada)
- **Identidad Maven**: `com.codistack.ollama.sb:ollama-web-v1:0.0.1-SNAPSHOT` (empaquetado `jar`).
- **Repositorio GitHub**: `https://github.com/codistack/ollama-spring-agy-ai-v1` (rama principal: `main`).
- **Paquete base**: `com.codistack.ollama.sb`.
- **Punto de entrada**: `com.codistack.ollama.sb.OllamaWebV1Application`.
- **Capa web REST (`AiController`)**: expone el prefijo `/api/ai` con tres endpoints que devuelven texto plano (`String`):
  - `GET /api/ai/generate?prompt=...` (por defecto: `¿Qué es Spring AI?`) — responde como asistente experto en programación en español, claro, preciso y didáctico.
  - `GET /api/ai/greeting?name=...` (por defecto: `Mesías`) — genera un saludo de cinco líneas en mandarín seguido de su traducción al español.
  - `POST /api/ai/expert` (`Content-Type: text/plain`, `@RequestBody String userPrompt`) — responde consultas de Java y Spring Boot de forma clara y simple.
- **Capa de servicio (`AiService` / `AiServiceImpl`)**: encapsula las llamadas al LLM a través de `ChatClient` (construido a partir de `ChatClient.Builder` inyectado por constructor) y define los prompts de sistema con Java text blocks.
- **Integración con Ollama**: configurada en `src/main/resources/application.properties` apuntando a `http://localhost:11434` con el modelo `qwen3.5:9b`, razonamiento desactivado (`think=false`), retención en memoria `30m`, ventana de contexto `4096`, máximo de `256` tokens por respuesta y temperatura `0.3`.
- **Alcance actual**: todavía **no** incluye persistencia (JPA/H2), validación declarativa, DTOs tipados, manejo global de excepciones, streaming ni vistas Thymeleaf (pendientes para fases futuras según `PLAN.md`).

### Stack y dependencias actuales (`pom.xml`)
- **Framework**: Spring Boot `4.0.6` (`org.springframework.boot:spring-boot-starter-parent:4.0.6`) + Spring AI `2.0.3` (`org.springframework.ai:spring-ai-bom:2.0.3`).
- **Lenguaje / Runtime**: Java `25` (`<java.version>25</java.version>`).
- **Herramienta de build**: Maven Wrapper `3.3.4` (`mvnw` / `mvnw.cmd`) -> Apache Maven `3.10.2`.
- **Dependencias activas**:
  - `org.springframework.boot:spring-boot-starter-webmvc` — Spring Web MVC con Tomcat embebido (starter modular de Spring Boot 4).
  - `org.springframework.ai:spring-ai-starter-model-ollama` — integración Spring AI `2.0.3` con Ollama (`ChatClient`).
  - `org.springframework.boot:spring-boot-devtools` (`runtime`, `optional=true`) — reinicio rápido en desarrollo.
  - `org.springframework.boot:spring-boot-starter-webmvc-test` (`test`) — utilidades de pruebas web MVC (`@WebMvcTest`, `MockMvc`) y JUnit 5.

> **Notas técnicas importantes (Spring Boot 4 + Spring AI 2.0.3)**:
> - Este proyecto usa los starters modulares de Spring Boot 4 (`spring-boot-starter-webmvc` y `spring-boot-starter-webmvc-test`); `@WebMvcTest` se importa desde `org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest`.
> - Para mocks en slices web de Spring Boot 4, usa `@MockitoBean` (`org.springframework.test.context.bean.override.mockito.MockitoBean`), no `@MockBean`.
> - En Spring AI `2.0.3`, los prefijos vigentes para Ollama son `spring.ai.ollama.chat.*` (`spring.ai.ollama.chat.options.*` está deprecado).

---

## 2. Estructura del repositorio

```text
ollama-web-v1/
├── .agents/skills/
│   ├── spring-boot-best-practices/           # Skill local de mejores prácticas Spring Boot
│   │   ├── SKILL.md
│   │   └── references/
│   │       ├── architecture-examples.md
│   │       └── thymeleaf-tailwind-layout.md
│   ├── spring-boot-best-practices-workspace/ # Artefactos de evaluación/benchmark de la skill
│   ├── skill-creator/                        # Skill para crear, editar y evaluar skills
│   ├── supabase/                             # Skill oficial de Supabase (DB, Auth, CLI, MCP, logs)
│   └── supabase-postgres-best-practices/     # Mejores prácticas de PostgreSQL mantenidas por Supabase
├── .mvn/wrapper/
│   └── maven-wrapper.properties            # Maven Wrapper 3.3.4 -> Apache Maven 3.10.2
├── src/
│   ├── main/
│   │   ├── java/com/codistack/ollama/sb/
│   │   │   ├── OllamaWebV1Application.java # Clase principal @SpringBootApplication
│   │   │   ├── controller/
│   │   │   │   └── AiController.java       # @RestController /api/ai (/generate, /greeting, /expert)
│   │   │   └── service/
│   │   │       ├── AiService.java          # Contrato del servicio de generación IA
│   │   │       └── AiServiceImpl.java      # Implementación con ChatClient.Builder
│   │   └── resources/
│   │       ├── application.properties      # Configuración de app y Spring AI / Ollama
│   │       ├── static/                     # Recursos estáticos (actualmente vacío)
│   │       └── templates/                  # Plantillas de vistas (actualmente vacío)
│   └── test/
│       └── java/com/codistack/ollama/sb/
│           ├── OllamaWebV1ApplicationTests.java # Carga de contexto @SpringBootTest (1 test)
│           ├── controller/
│           │   └── AiControllerTest.java        # Slice @WebMvcTest + MockMvc (5 tests)
│           └── service/
│               └── AiServiceImplTest.java       # Unit tests con Mockito sobre ChatClient (3 tests)
├── AGENTS.md                               # Este archivo (contexto y reglas para agentes)
├── README.md                               # Documentación de uso, configuración y API
├── PLAN.md                                 # Plan de implementación vigente en la raíz del repo
├── pom.xml                                 # Configuración Maven
├── mvnw / mvnw.cmd                         # Maven Wrapper (Unix / Windows)
├── .gitattributes                          # LF para /mvnw, CRLF para *.cmd
└── .gitignore
```

---

## 3. Configuración vigente (`src/main/resources/application.properties`)

| Propiedad | Valor actual | Propósito |
| --- | --- | --- |
| `spring.application.name` | `ollama-web-v1` | Nombre de la aplicación Spring Boot |
| `spring.ai.ollama.base-url` | `http://localhost:11434` | URL base del servidor Ollama |
| `spring.ai.ollama.chat.model` | `qwen3.5:9b` | Modelo de chat utilizado en Ollama |
| `spring.ai.ollama.chat.think` | `false` | Desactiva el modo de razonamiento extendido del modelo |
| `spring.ai.ollama.chat.keep-alive` | `30m` | Tiempo que Ollama mantiene el modelo cargado en memoria |
| `spring.ai.ollama.chat.num-ctx` | `4096` | Tamaño de la ventana de contexto (tokens) |
| `spring.ai.ollama.chat.num-predict` | `256` | Límite máximo de tokens generados por respuesta |
| `spring.ai.ollama.chat.temperature` | `0.3` | Temperatura de muestreo para respuestas más deterministas |

---

## 4. Comandos de build, ejecución y pruebas

Usa **siempre** el Maven Wrapper del repositorio (no asumas `mvn` instalado globalmente):

### Windows (PowerShell / CMD)
```powershell
.\mvnw.cmd --version                     # Verifica Maven Wrapper y JDK 25
.\mvnw.cmd test                          # Ejecuta la suite completa de pruebas (sin requerir Ollama)
.\mvnw.cmd clean verify                  # Limpia, compila, ejecuta pruebas y empaqueta el JAR
.\mvnw.cmd -DskipTests spring-boot:run   # Arranca la aplicación en modo desarrollo (puerto 8080)
.\mvnw.cmd package -DskipTests           # Empaqueta target/ollama-web-v1-0.0.1-SNAPSHOT.jar
```

### Linux / macOS
```bash
./mvnw --version
./mvnw test
./mvnw clean verify
./mvnw -DskipTests spring-boot:run
./mvnw package -DskipTests
```

### Suite de pruebas actual (9 tests, ejecución offline)
Todas las pruebas corren sin necesidad de tener Ollama encendido:
- `AiControllerTest` (`@WebMvcTest(AiController.class)`): verifica `GET /api/ai/generate`, `GET /api/ai/greeting` (con parámetros personalizados y por defecto) y `POST /api/ai/expert` (`text/plain`) usando `MockMvc` y `@MockitoBean`.
- `AiServiceImplTest` (`@ExtendWith(MockitoExtension.class)`): verifica los prompts de sistema y de usuario enviados al `ChatClient` en `generate`, `greeting` y `askJavaSpringExpert`.
- `OllamaWebV1ApplicationTests` (`@SpringBootTest`): valida la carga del contexto Spring y el enlace de propiedades de Spring AI.

---

## 5. Convenciones de código y arquitectura

- **Paquete base**: Mantén todo el código bajo `com.codistack.ollama.sb`. Al crecer el proyecto, organiza en subpaquetes por responsabilidad o feature (por ejemplo: `controller`, `service`, `repository`, `model`, `dto`, `mapper`, `config`, `exception`).
- **Java 25**: Prefiere características modernas del lenguaje (`record` para DTOs/respuestas inmutables, text blocks para prompts multilínea, pattern matching, `var` cuando mejore legibilidad).
- **Inyección de dependencias**: Usa inyección por constructor; evita inyección por campo (`@Autowired` sobre atributos en código de producción).
- **Separación de capas**:
  - Los controladores delegan toda lógica y llamadas a IA a interfaces de servicio (`AiService`).
  - Las implementaciones de servicio (`AiServiceImpl`) encapsulan el uso de `ChatClient` y los prompts del sistema.
- **Configuración**:
  - Mantén `src/main/resources/application.properties` en formato `.properties` (no migrar a `.yml` salvo solicitud explícita).
  - Usa propiedades tipadas con `@ConfigurationProperties` cuando un módulo requiera varias opciones de configuración propias.
  - **Nunca** guardes secretos, API keys o tokens directamente en `application.properties`; usa variables de entorno (por ejemplo `${OLLAMA_BASE_URL:http://localhost:11434}`).
- **Pruebas**:
  - Todo controlador, servicio o integración nueva debe incluir pruebas automatizadas bajo `src/test/java/com/codistack/ollama/sb/` que puedan ejecutarse sin depender de servicios externos activos.
  - Usa pruebas unitarias rápidas para lógica de negocio y slices web (`@WebMvcTest`) o `@SpringBootTest` para validar endpoints y contexto.
- **Mantenimiento de `pom.xml`**:
  - Conserva los overrides vacíos del parent POM (`<licenses>`, `<developers>`, `<scm>`) generados por Spring Initializr salvo que se definan metadatos reales.
  - Respeta los finales de línea definidos en `.gitattributes` (`LF` en `mvnw`, `CRLF` en `*.cmd`).

---

## 6. Reglas obligatorias de flujo de trabajo para agentes

1. **Planes siempre en la raíz del repositorio y visibles en el chat**:
   - Cada vez que elabores un plan de implementación o trabajes en modo planificación (`/plan`), **guarda siempre el plan en la raíz del repositorio** (actualizando `PLAN.md` o creando un archivo de plan `.md` en la raíz si se solicita uno separado).
   - **Muestra también el plan completo directamente en el chat** para que el usuario pueda leerlo y aprobarlo de inmediato sin tener que abrir archivos externos.
   - No ejecutes cambios de código antes de recibir aprobación cuando estés en modo planificación.
2. **Verificación obligatoria antes de finalizar**:
   - Tras cualquier cambio en código fuente, configuración o `pom.xml`, ejecuta `.\mvnw.cmd test` (o `.\mvnw.cmd clean verify`) y reporta el resultado real.
   - Si el entorno restringe red o ejecución de JDK dentro de un sandbox, informa al usuario claramente antes de reintentar fuera del sandbox.
3. **Cambios enfocados y documentación sincronizada**:
   - Evita introducir dependencias o abstracciones innecesarias que no respondan a un requisito actual.
   - Mantén actualizados `AGENTS.md`, `README.md` y `PLAN.md` cuando cambien endpoints, propiedades de configuración, dependencias clave, versiones de Spring Boot/Spring AI/Java o fases del proyecto.

---

## 7. Available skills

Todas las skills locales residen en `.agents/skills/`:

- **`spring-boot-best-practices`** (`.agents/skills/spring-boot-best-practices/SKILL.md`): Genera y extiende proyectos Spring Boot (APIs REST básicas y monolitos Spring Web con Thymeleaf + Tailwind CSS) con arquitectura en capas (`controllers`, `services`, `repositories`, `models`), DTOs basados en Java `record` (sin campos sensibles/auditoría), mappers explícitos (`entity -> dto` y `dto -> entity`), Java 25, Spring Boot 4.1.0+, `application.properties` y Maven Wrapper vía `https://start.spring.io/`. Incluye referencias en `.agents/skills/spring-boot-best-practices/references/`.
- **`skill-creator`** (`.agents/skills/skill-creator/SKILL.md`): Crea, modifica, optimiza y evalúa skills (redacción de `SKILL.md`, creación de `evals`, benchmarks y mejora de descripciones de activación).
- **`supabase`** (`.agents/skills/supabase/SKILL.md`): Guía operativa para cualquier tarea con productos de Supabase (Database, Auth, Edge Functions, Realtime, Storage, Vectors, Cron, Queues, CLI, MCP, RLS y diagnóstico de errores/logs).
- **`supabase-postgres-best-practices`** (`.agents/skills/supabase-postgres-best-practices/SKILL.md`): Mejores prácticas de PostgreSQL (diseño de esquemas, tipos de datos, migraciones, índices, RLS, triggers, funciones, `EXPLAIN`, conexiones y rendimiento).

## 8. Skill trigger rules

Antes de ejecutar una tarea que coincida con alguna regla siguiente, el agente **DEBE leer primero el archivo `SKILL.md` correspondiente**:

- **`spring-boot-best-practices`** (`.agents/skills/spring-boot-best-practices/SKILL.md`):
  - **Cuándo se gatilla**:
    1. El usuario pide crear una API REST básica en `Spring Boot` o inicializar un proyecto nuevo desde `start.spring.io`.
    2. El usuario pide crear o extender un monolito o interfaz web con `Spring Web` (Thymeleaf + Tailwind CSS).
    3. El usuario pide crear, agregar o modificar cualquier `entity` (`model`), `repository`, `service`, `controller`, `dto` o `mapper` de Spring.
  - **Referencias asociadas**: leer `references/architecture-examples.md` al implementar capas Java y `references/thymeleaf-tailwind-layout.md` al construir vistas web Thymeleaf + Tailwind.
- **`skill-creator`** (`.agents/skills/skill-creator/SKILL.md`):
  - **Cuándo se gatilla**: el usuario pide crear una skill nueva desde cero, editar/optimizar una skill existente, generar `evals` o medir el rendimiento/activación de una skill.
- **`supabase`** (`.agents/skills/supabase/SKILL.md`):
  - **Cuándo se gatilla**: el usuario trabaja con cualquier producto o integración de Supabase (Auth, Database, Storage, Edge Functions, Realtime, CLI, servidor MCP, RLS o depuración de logs/errores en Supabase).
- **`supabase-postgres-best-practices`** (`.agents/skills/supabase-postgres-best-practices/SKILL.md`):
  - **Cuándo se gatilla**: antes de escribir o modificar cualquier objeto en PostgreSQL (tablas, columnas, migraciones, políticas RLS, índices, triggers, funciones SQL, `pgvector`, `pg_cron` o diagnóstico de consultas lentas/bloqueos).
