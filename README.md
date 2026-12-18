# ollama-web-v1

Aplicación web REST construida con **Spring Boot 4.0.6**, **Java 25** y **Spring AI 2.0.3** para consumir modelos de lenguaje locales ejecutados en **Ollama** a través de `ChatClient`.

---

## Características actuales

- API REST bajo `/api/ai` respaldada por Spring AI `ChatClient` y Ollama.
- Endpoint de generación técnica en español (`GET /api/ai/generate`) con rol de asistente experto en programación.
- Endpoint de saludo personalizado (`GET /api/ai/greeting`) que responde en cinco líneas en mandarín seguidas de su traducción al español.
- Endpoint de consultas Java y Spring Boot (`POST /api/ai/expert`) que recibe un `userPrompt` en texto plano (`text/plain`) y responde de forma clara y simple.
- Arquitectura limpia por capas (`controller` -> `service`) con inyección por constructor.
- Suite de pruebas automatizadas (unitarias, slice `@WebMvcTest` y carga de contexto) ejecutable sin necesidad de tener Ollama encendido.

---

## Stack tecnológico

| Tecnología | Versión / Detalle |
| --- | --- |
| **Java** | `25` |
| **Spring Boot** | `4.0.6` (`spring-boot-starter-webmvc`, `spring-boot-devtools`, `spring-boot-starter-webmvc-test`) |
| **Spring AI** | `2.0.3` (`spring-ai-bom`, `spring-ai-starter-model-ollama`) |
| **Proveedor LLM** | Ollama (modelo por defecto: `qwen3.5:9b`) |
| **Build** | Maven Wrapper `3.3.4` (Apache Maven `3.10.2`) |
| **Testing** | JUnit 5, Mockito, Spring MockMvc (`@WebMvcTest`), `@SpringBootTest` |

---

## Requisitos previos

1. **JDK 25** instalado y disponible en `JAVA_HOME` / `PATH`.
2. **Ollama** instalado y ejecutándose localmente en `http://localhost:11434`.
3. Modelo configurado descargado en Ollama:
   ```bash
   ollama pull qwen3.5:9b
   ```
   *(No es necesario instalar Maven de forma global; el proyecto incluye Maven Wrapper `mvnw` / `mvnw.cmd`.)*

---

## Estructura del proyecto

```text
ollama-web-v1/
├── src/
│   ├── main/
│   │   ├── java/com/codistack/ollama/sb/
│   │   │   ├── OllamaWebV1Application.java
│   │   │   ├── controller/
│   │   │   │   └── AiController.java           # Endpoints REST /api/ai
│   │   │   └── service/
│   │   │       ├── AiService.java              # Contrato de servicio IA
│   │   │       └── AiServiceImpl.java          # Implementación con ChatClient
│   │   └── resources/
│   │       ├── application.properties          # Configuración de Spring Boot y Ollama
│   │       ├── static/
│   │       └── templates/
│   └── test/
│       └── java/com/codistack/ollama/sb/
│           ├── OllamaWebV1ApplicationTests.java
│           ├── controller/
│           │   └── AiControllerTest.java
│           └── service/
│               └── AiServiceImplTest.java
├── AGENTS.md                                   # Contexto y reglas para agentes de codificación
├── PLAN.md                                     # Plan de implementación y registro de fases
├── README.md                                   # Esta documentación
├── pom.xml
├── mvnw / mvnw.cmd
└── .mvn/wrapper/maven-wrapper.properties
```

---

## Configuración

La configuración se encuentra en `src/main/resources/application.properties` utilizando los prefijos vigentes de **Spring AI 2.0.3** (`spring.ai.ollama.chat.*`):

```properties
spring.application.name=ollama-web-v1

spring.ai.ollama.base-url=http://localhost:11434
spring.ai.ollama.chat.model=qwen3.5:9b
spring.ai.ollama.chat.think=false
spring.ai.ollama.chat.keep-alive=30m
spring.ai.ollama.chat.num-ctx=4096
spring.ai.ollama.chat.num-predict=256
spring.ai.ollama.chat.temperature=0.3
```

| Propiedad | Valor por defecto | Descripción |
| --- | --- | --- |
| `spring.ai.ollama.base-url` | `http://localhost:11434` | URL del servidor Ollama |
| `spring.ai.ollama.chat.model` | `qwen3.5:9b` | Nombre del modelo en Ollama |
| `spring.ai.ollama.chat.think` | `false` | Desactiva el pensamiento extendido del modelo |
| `spring.ai.ollama.chat.keep-alive` | `30m` | Tiempo de permanencia del modelo en memoria |
| `spring.ai.ollama.chat.num-ctx` | `4096` | Ventana máxima de contexto en tokens |
| `spring.ai.ollama.chat.num-predict` | `256` | Máximo de tokens a generar por respuesta |
| `spring.ai.ollama.chat.temperature` | `0.3` | Nivel de creatividad/aleatoriedad de la salida |

Puedes sobrescribir cualquier propiedad al arrancar (por ejemplo, para usar otro modelo o URL de Ollama):

```powershell
.\mvnw.cmd -DskipTests spring-boot:run "-Dspring-boot.run.arguments=--spring.ai.ollama.chat.model=llama3.2"
```

---

## Ejecución local

### 1. Arrancar en modo desarrollo

**Windows (PowerShell / CMD):**
```powershell
.\mvnw.cmd -DskipTests spring-boot:run
```

**Linux / macOS:**
```bash
./mvnw -DskipTests spring-boot:run
```

La aplicación queda disponible por defecto en `http://localhost:8080`.

### 2. Empaquetar y ejecutar el JAR

**Windows (PowerShell / CMD):**
```powershell
.\mvnw.cmd clean verify
java -jar target\ollama-web-v1-0.0.1-SNAPSHOT.jar
```

**Linux / macOS:**
```bash
./mvnw clean verify
java -jar target/ollama-web-v1-0.0.1-SNAPSHOT.jar
```

---

## Endpoints de la API

### `GET /api/ai/generate`
Genera una respuesta técnica en español actuando como asistente experto en programación.

- **Query param**: `prompt` *(opcional; valor por defecto: `¿Qué es Spring AI?`)*
- **Respuesta**: `200 OK` (`text/plain;charset=UTF-8`) con el texto generado por Ollama.

**Ejemplos:**
```bash
# Con valor por defecto
curl "http://localhost:8080/api/ai/generate"

# Con prompt personalizado
curl --get --data-urlencode "prompt=Explica la inyección de dependencias en Spring" \
  "http://localhost:8080/api/ai/generate"
```

```powershell
# PowerShell
Invoke-RestMethod "http://localhost:8080/api/ai/generate?prompt=¿Qué es Java 25?"
```

### `GET /api/ai/greeting`
Genera un saludo personalizado de cinco líneas en mandarín seguido de su traducción al español.

- **Query param**: `name` *(opcional; valor por defecto: `Mesías`)*
- **Respuesta**: `200 OK` (`text/plain;charset=UTF-8`) con el saludo generado.

**Ejemplos:**
```bash
# Con valor por defecto
curl "http://localhost:8080/api/ai/greeting"

# Con nombre personalizado
curl --get --data-urlencode "name=Ana" "http://localhost:8080/api/ai/greeting"
```

```powershell
# PowerShell
Invoke-RestMethod "http://localhost:8080/api/ai/greeting?name=Ana"
```

### `POST /api/ai/expert`
Responde consultas sobre Java y Spring Boot de forma clara y simple actuando como un experto en Java y Spring Boot.

- **Request body**: `text/plain` con el `userPrompt` del usuario.
- **Respuesta**: `200 OK` (`text/plain;charset=UTF-8`) con el texto generado por Ollama.

**Ejemplos:**
```bash
curl -X POST "http://localhost:8080/api/ai/expert" \
  -H "Content-Type: text/plain" \
  -d "¿Cuál es la diferencia entre @Component y @Service en Spring Boot?"
```

```powershell
# PowerShell
Invoke-RestMethod -Method Post -Uri "http://localhost:8080/api/ai/expert" `
  -ContentType "text/plain; charset=utf-8" `
  -Body "¿Qué es un record en Java 25?"
```

---

## Pruebas automatizadas

Las pruebas **no requieren** que Ollama esté en ejecución (las llamadas a `ChatClient` y `AiService` están mockeadas en las pruebas unitarias y web).

**Windows (PowerShell / CMD):**
```powershell
.\mvnw.cmd test
```

**Linux / macOS:**
```bash
./mvnw test
```

### Cobertura actual (9 tests)
- `AiControllerTest` (5 tests): valida `GET /api/ai/generate`, `GET /api/ai/greeting` (con parámetros personalizados y por defecto) y `POST /api/ai/expert` (`text/plain`) usando `@WebMvcTest` y `MockMvc`.
- `AiServiceImplTest` (3 tests): valida los prompts de sistema/usuario y la invocación a `ChatClient` en `generate`, `greeting` y `askJavaSpringExpert` con Mockito.
- `OllamaWebV1ApplicationTests` (1 test): verifica que el contexto completo de Spring Boot cargue correctamente.

---

## Documentación adicional

- [`PLAN.md`](PLAN.md): registro de fases completadas y próximas evoluciones planificadas.
- [`AGENTS.md`](AGENTS.md): guía de arquitectura, convenciones y flujo de trabajo para agentes y colaboradores.
