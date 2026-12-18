# Plan de Implementación — `ollama-web-v1`

## 1. Objetivo del proyecto
Construir la aplicación web `ollama-web-v1` con **Spring Boot `4.0.6`**, **Java `25`** y **Spring AI `2.0.3`** integrada con **Ollama**, evolucionando de forma incremental por fases verificadas con Maven Wrapper (`.\mvnw.cmd`).

---

## 2. Estado actual del stack y dependencias (`pom.xml`)
- **Identidad Maven**: `com.codistack.ollama.sb:ollama-web-v1:0.0.1-SNAPSHOT` (`jar`)
- **Paquete base**: `com.codistack.ollama.sb`
- **Runtime / Framework**:
  - Java `25` (`<java.version>25</java.version>`, verificado localmente con Oracle JDK `25.0.5.0.3` LTS)
  - Spring Boot `4.0.6` (`spring-boot-starter-parent:4.0.6`)
  - Spring AI `2.0.3` (`org.springframework.ai:spring-ai-bom:2.0.3`)
  - Maven Wrapper `3.3.4` (`mvnw`, `mvnw.cmd`) -> Apache Maven `3.10.2`
- **Dependencias activas**:
  - `org.springframework.boot:spring-boot-starter-webmvc`
  - `org.springframework.ai:spring-ai-starter-model-ollama`
  - `org.springframework.boot:spring-boot-devtools` (`runtime`, `optional=true`)
  - `org.springframework.boot:spring-boot-starter-webmvc-test` (`test`)
- **Pendientes para fases posteriores (no incluidas en Fase 1)**:
  - `spring-boot-starter-data-jpa`, `h2`, `spring-boot-starter-validation`, `spring-boot-starter-actuator`, `spring-boot-starter-thymeleaf`.

---

## 3. Registro de fases y estado

### Fase 0 — Bootstrap, gobernanza y skills `[COMPLETADA]`
- Generación del proyecto base desde `https://start.spring.io` con Spring Boot `4.0.6`, Java `25` y Maven Wrapper.
- Creación de `AGENTS.md` y `PLAN.md` en la raíz del repositorio (con regla obligatoria de mantener el plan en la raíz y mostrarlo en el chat).
- Creación de la skill local `.agents/skills/spring-boot-best-practices/` (`SKILL.md`, `references/architecture-examples.md`, `references/thymeleaf-tailwind-layout.md`) y registro en `AGENTS.md`.

### Fase 1 — Base funcional mínima Spring AI + Ollama `[COMPLETADA]`
- **`pom.xml`**: Incorporación de `spring-ai-bom:2.0.3` y `spring-ai-starter-model-ollama`.
- **`src/main/resources/application.properties`**: Configuración organizada por secciones usando prefijos vigentes de Spring AI `2.0.3` (`spring.ai.ollama.base-url`, `spring.ai.ollama.chat.model=qwen3.5:9b`, `spring.ai.ollama.chat.think=false`, `spring.ai.ollama.chat.keep-alive=30m`, `spring.ai.ollama.chat.num-ctx=4096`, `spring.ai.ollama.chat.num-predict=256`, `spring.ai.ollama.chat.temperature=0.3`).
- **Capa de servicio (`com.codistack.ollama.sb.service`)**:
  - `AiService` (interfaz con `generate(String prompt)` y `greeting(String name)`).
  - `AiServiceImpl` (`@Service`, inyección de `ChatClient.Builder` por constructor y prompts de sistema con text blocks).
- **Capa controlador (`com.codistack.ollama.sb.controller`)**:
  - `AiController` (`@RestController`, `/api/ai`, `GET /generate` y `GET /greeting` con valores por defecto).
- **Pruebas unitarias (sin Ollama encendido)**:
  - `AiServiceImplTest` (JUnit 5 + Mockito sobre `ChatClient.Builder`, `ChatClient`, `ChatClientRequestSpec`, `CallResponseSpec`).
  - `AiControllerTest` (`@WebMvcTest(AiController.class)` de `org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest`, `MockMvc` y `@MockitoBean`).
  - `OllamaWebV1ApplicationTests` (carga del contexto completo y enlace de propiedades).

### Próximas fases (pendientes de definir / aprobar) `[PENDIENTE]`
- **Fase 2 (candidata)**: A definir según prioridad del usuario (por ejemplo: persistencia de historial/prompts con Spring Data JPA + H2, validación + DTOs con `record` + manejo global de errores, streaming de respuestas o interfaz web con Thymeleaf + Tailwind CSS).

---

## 4. Verificación más reciente
- **Comando**: `.\mvnw.cmd test`
- **Resultado**: `BUILD SUCCESS` (`4.969 s`) — **7 tests ejecutados, 0 fallos, 0 errores, 0 omitidos** (`AiControllerTest`: 4, `AiServiceImplTest`: 2, `OllamaWebV1ApplicationTests`: 1).
- **Prueba manual con Ollama local**:
  - Arranque: `.\mvnw.cmd -DskipTests spring-boot:run`
  - Endpoints: `GET http://localhost:8080/api/ai/generate` y `GET http://localhost:8080/api/ai/greeting`.
