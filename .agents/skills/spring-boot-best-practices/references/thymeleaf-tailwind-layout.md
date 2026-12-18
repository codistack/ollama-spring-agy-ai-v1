# Plantillas Thymeleaf + Tailwind CSS (Monolito Spring Web)

Usa esta estructura bajo `src/main/resources/templates/` para garantizar HTML semántico (`<header>`, `<nav>`, `<main>`, `<footer>`), fragmentos compartidos y contenido principal centrado.

## 1. Layout base (`templates/layouts/base.html`)

```html
<!DOCTYPE html>
<html lang="es" xmlns:th="http://www.thymeleaf.org"
      th:fragment="layout(pageTitle, content)">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title th:text="${pageTitle}">Aplicación Spring Web</title>
    <script src="https://cdn.tailwindcss.com"></script>
</head>
<body class="min-h-screen flex flex-col bg-slate-50 text-slate-900">
    <div th:replace="~{fragments/header :: siteHeader}"></div>

    <main class="flex-1 w-full max-w-5xl mx-auto px-4 py-8">
        <th:block th:replace="${content}"></th:block>
    </main>

    <div th:replace="~{fragments/footer :: siteFooter}"></div>
</body>
</html>
```

## 2. Header y Navbar (`templates/fragments/header.html`)

```html
<!DOCTYPE html>
<html lang="es" xmlns:th="http://www.thymeleaf.org">
<body>
<header th:fragment="siteHeader" class="bg-white border-b border-slate-200">
    <nav class="max-w-5xl mx-auto px-4 h-16 flex items-center justify-between" aria-label="Principal">
        <a th:href="@{/}" class="text-lg font-semibold tracking-tight text-slate-900">
            Spring App
        </a>
        <ul class="flex items-center gap-6 text-sm font-medium text-slate-600">
            <li><a th:href="@{/}" class="hover:text-slate-900">Inicio</a></li>
            <li><a th:href="@{/actuator/health}" class="hover:text-slate-900">Estado</a></li>
        </ul>
    </nav>
</header>
</body>
</html>
```

## 3. Footer (`templates/fragments/footer.html`)

```html
<!DOCTYPE html>
<html lang="es" xmlns:th="http://www.thymeleaf.org">
<body>
<footer th:fragment="siteFooter" class="bg-white border-t border-slate-200 mt-auto">
    <div class="max-w-5xl mx-auto px-4 py-4 text-center text-sm text-slate-500">
        Construido con Spring Boot, Thymeleaf y Tailwind CSS
    </div>
</footer>
</body>
</html>
```

## 4. Vista de ejemplo usando el layout (`templates/home/index.html`)

```html
<!DOCTYPE html>
<html lang="es" xmlns:th="http://www.thymeleaf.org"
      th:replace="~{layouts/base :: layout('Inicio', ~{::section})}">
<body>
<section class="space-y-4">
    <h1 class="text-2xl font-bold tracking-tight">Panel principal</h1>
    <p class="text-slate-600">Vista renderizada con layout reutilizable de Thymeleaf y Tailwind CSS.</p>
</section>
</body>
</html>
```
