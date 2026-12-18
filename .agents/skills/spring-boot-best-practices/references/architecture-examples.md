# Ejemplos de arquitectura por capas (Java 25 / Spring Boot 4.1+)

Referencia de implementación para un recurso de dominio (`PromptEntry`) bajo el paquete base `com.codistack.ollama.sb.<artifact>.app`.

## 1. Entidad JPA (`models/PromptEntry.java`)

```java
package com.codistack.ollama.sb.demo.app.models;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "prompt_entries")
public class PromptEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String title;

    @Column(nullable = false, length = 2000)
    private String content;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();

    protected PromptEntry() {}

    public PromptEntry(String title, String content) {
        this.title = title;
        this.content = content;
    }

    @PreUpdate
    void onUpdate() {
        this.updatedAt = Instant.now();
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
}
```

## 2. DTO único con `record` (`models/PromptEntryDto.java`)

Mismo DTO para request y response; excluye campos sensibles (`password`) y auditoría (`created_at`, `updated_at`, `create_at`, `update_at`).

```java
package com.codistack.ollama.sb.demo.app.models;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PromptEntryDto(
        Long id,
        @NotBlank @Size(max = 120) String title,
        @NotBlank @Size(max = 2000) String content
) {}
```

## 3. Mapper explícito (`models/PromptEntryMapper.java`)

```java
package com.codistack.ollama.sb.demo.app.models;

import org.springframework.stereotype.Component;

@Component
public class PromptEntryMapper {

    public PromptEntryDto toDto(PromptEntry entity) {
        return new PromptEntryDto(entity.getId(), entity.getTitle(), entity.getContent());
    }

    public PromptEntry toEntity(PromptEntryDto dto) {
        return new PromptEntry(dto.title(), dto.content());
    }

    public void updateEntity(PromptEntry entity, PromptEntryDto dto) {
        entity.setTitle(dto.title());
        entity.setContent(dto.content());
    }
}
```

## 4. Repository (`repositories/PromptEntryRepository.java`)

```java
package com.codistack.ollama.sb.demo.app.repositories;

import com.codistack.ollama.sb.demo.app.models.PromptEntry;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PromptEntryRepository extends JpaRepository<PromptEntry, Long> {
}
```

## 5. Service (`services/PromptEntryService.java`)

```java
package com.codistack.ollama.sb.demo.app.services;

import com.codistack.ollama.sb.demo.app.models.PromptEntryDto;
import com.codistack.ollama.sb.demo.app.models.PromptEntryMapper;
import com.codistack.ollama.sb.demo.app.repositories.PromptEntryRepository;
import java.util.List;
import java.util.NoSuchElementException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class PromptEntryService {

    private final PromptEntryRepository repository;
    private final PromptEntryMapper mapper;

    public PromptEntryService(PromptEntryRepository repository, PromptEntryMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    public List<PromptEntryDto> findAll() {
        return repository.findAll().stream().map(mapper::toDto).toList();
    }

    public PromptEntryDto findById(Long id) {
        return repository.findById(id)
                .map(mapper::toDto)
                .orElseThrow(() -> new NoSuchElementException("Registro no encontrado: " + id));
    }

    @Transactional
    public PromptEntryDto create(PromptEntryDto dto) {
        var saved = repository.save(mapper.toEntity(dto));
        return mapper.toDto(saved);
    }

    @Transactional
    public PromptEntryDto update(Long id, PromptEntryDto dto) {
        var entity = repository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Registro no encontrado: " + id));
        mapper.updateEntity(entity, dto);
        return mapper.toDto(repository.save(entity));
    }

    @Transactional
    public void delete(Long id) {
        repository.deleteById(id);
    }
}
```

## 6. Controller (`controllers/PromptEntryController.java`)

```java
package com.codistack.ollama.sb.demo.app.controllers;

import com.codistack.ollama.sb.demo.app.models.PromptEntryDto;
import com.codistack.ollama.sb.demo.app.services.PromptEntryService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/prompts")
public class PromptEntryController {

    private final PromptEntryService service;

    public PromptEntryController(PromptEntryService service) {
        this.service = service;
    }

    @GetMapping
    public List<PromptEntryDto> list() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public PromptEntryDto getById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PromptEntryDto create(@Valid @RequestBody PromptEntryDto dto) {
        return service.create(dto);
    }

    @PutMapping("/{id}")
    public PromptEntryDto update(@PathVariable Long id, @Valid @RequestBody PromptEntryDto dto) {
        return service.update(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
```

## 7. Configuración base (`src/main/resources/application.properties`)

```properties
spring.application.name=demo
spring.datasource.url=jdbc:h2:mem:appdb;DB_CLOSE_DELAY=-1
spring.datasource.driverClassName=org.h2.Driver
spring.datasource.username=sa
spring.datasource.password=
spring.h2.console.enabled=true
spring.jpa.hibernate.ddl-auto=update
spring.jpa.open-in-view=false
management.endpoints.web.exposure.include=health,info
```
