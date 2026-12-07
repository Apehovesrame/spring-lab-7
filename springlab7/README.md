# Лабораторная работа №7: Получение JSON в приложениях (JavaFX + REST API)

## Цель работы

Изучить способы взаимодействия стороннего клиентского приложения (JavaFX) с серверным REST API, передачу и получение данных в формате JSON, а также сериализацию и десериализацию объектов при помощи библиотеки Jackson.

## Состав решения

1. **`springlab7`** — серверное Spring Boot приложение (порт `8080`, БД H2), предоставляющее REST API для предметной области «Учет военнослужащих» (Вариант №7).
2. **`javafx-client`** — десктопное приложение на JavaFX 23, взаимодействующее с сервером по HTTP.

## Архитектура проекта

* **Сервер (`springlab7`):**
  * `ServicemanRestController` (`/api/servicemen`, `/api/servicemen/{id}`, `/api/servicemen?rank=...`, `/api/ranks`, `/api/addresses`).
  * `SecurityConfig` (разрешен доступ без авторизации к `/api/**` для работы внешнего клиента).
  * `ServicemanDTO`, `ServicemanResponseDTO`, сущности `Serviceman`, `Rank`, `Address` с аннотациями `@JsonManagedReference` / `@JsonBackReference`.
* **JavaFX-клиент (`javafx-client`):**
  * `Dao<T, ID>` — обобщенный интерфейс доступа к данным (`findById`, `findAll`, `save`, `update`, `delete`, `deleteById`).
  * `ServicemanApiDao` — реализация DAO через `java.net.http.HttpClient` и `com.fasterxml.jackson.databind.ObjectMapper` (`JavaTimeModule`, `TypeReference`).
  * Модели: `Serviceman`, `Rank`, `Address`, `ServicemanDTO`.
  * Интерфейс: `main-view.fxml`, `MainController` (таблица `TableView`, поиск по ID, фильтр по званию, добавление, редактирование, удаление) и `ServicemanDialog`.

## Запуск

1. Запустить сервер:
   ```powershell
   cd SpringLAB7\springlab7
   .\mvnw.cmd spring-boot:run
   ```
2. Запустить JavaFX-клиент:
   ```powershell
   cd SpringLAB7\javafx-client
   .\mvnw.cmd javafx:run
   ```
