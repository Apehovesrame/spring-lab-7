# Лабораторная работа №7: Получение JSON в приложениях (JavaFX + REST API)

## Цель работы

Изучить способы взаимодействия стороннего клиентского приложения на JavaFX с серверным REST API по протоколу HTTP. Реализовать получение, поиск, создание, редактирование и удаление данных предметной области «Учет военнослужащих» (Вариант №7) в формате JSON с использованием библиотеки Jackson и отображением списка в компоненте `TableView`.

## Архитектура проекта

Решение состоит из двух проектов: серверного приложения **`springlab7`** и десктопного клиента **`javafx-client`**.

* **Стек:** Java 21, Spring Boot (4.1.1), Maven, Spring Data JPA, Spring Security, JavaFX 23, Jackson 2.16.0 (`jackson-databind`, `jackson-datatype-jsr310`), `java.net.http.HttpClient`.
* **СУБД:** H2 (In-Memory Database, `jdbc:h2:mem:militarydb`).

### Основные слои (сервер `springlab7`)

* **Controller (endpoints):**
  * `ServicemanRestController` (`@RequestMapping("/api")`) — REST API для работы с JSON:
    * `GET /api/servicemen` — получение списка всех военнослужащих (при передаче query-параметра `?rank=...` выполняется фильтрация по части названия звания);
    * `GET /api/servicemen/{id}` — получение военнослужащего по ID (возвращает `404 Not Found`, если запись не найдена);
    * `POST /api/servicemen` — создание нового военнослужащего по `ServicemanDTO` (`201 Created`);
    * `POST /api/servicemen/dto` — создание записи с возвратом `ServicemanResponseDTO`;
    * `PUT /api/servicemen/{id}` — обновление данных военнослужащего по ID и `ServicemanDTO`;
    * `DELETE /api/servicemen/{id}` — удаление военнослужащего по ID (`204 No Content`);
    * `GET /api/ranks` — получение справочника всех званий;
    * `GET /api/addresses` — получение справочника всех адресов.
  * `ServicemanController`, `LoginController` — веб-интерфейс (Thymeleaf) из предыдущих лабораторных работ.
* **Repository:**
  * `ServicemanRepository` (наследует `CrudRepository<Serviceman, Long>`) — методы поиска `findBySurnameContainsIgnoreCase`, `findByRankTitleIgnoreCase`, `findByRankTitleContainsIgnoreCase` (используется для фильтрации в ЛБ7), `findByAddressCityIgnoreCase`.
  * `RankRepository` (`findByTitleIgnoreCase`), `AddressRepository`, `UserRepository` (`findByUsername`).
* **Service:** `UserService` (реализация `UserDetailsService` для Spring Security).
* **Config:** `SecurityConfig` — разрешен доступ без аутентификации к `/api/**` и `/h2-console/**` (`.permitAll()`), а также отключена проверка CSRF для `/api/**` (`.ignoringRequestMatchers("/api/**", "/h2-console/**")`), чтобы JavaFX-клиент мог свободно отправлять `GET`, `POST`, `PUT` и `DELETE` запросы.

### Основные слои (клиент `javafx-client`)

* **Модуль и зависимости (`module-info.java`, `pom.xml`):**
  * Подключены `javafx.controls`, `javafx.fxml`, `java.net.http`, `com.fasterxml.jackson.databind`, `com.fasterxml.jackson.datatype.jsr310`.
  * Пакет `ru.kafpin.javafxclient.models` открыт (`opens ... to javafx.base, com.fasterxml.jackson.databind`) для доступа через рефлексию со стороны `TableView` и Jackson.
* **View & Controller:**
  * `main-view.fxml` — разметка окна (`BorderPane`) с панелью управления слева (кнопки *Новый*, *Редактировать*, *Удалить*, поиск по ID *Получить {id}*, фильтр *По званию*, *Очистить*) и таблицей `TableView` по центру.
  * `MainController` — настраивает колонки таблицы (`PropertyValueFactory` и `SimpleStringProperty`), обрабатывает события кнопок и обновляет `ObservableList<Serviceman>`.
  * `ServicemanDialog` — модальное окно с полями ввода, `DatePicker` и выпадающими списками (`ComboBox<Rank>`, `ComboBox<Address>`) для создания и редактирования записей.
  * `HelloApplication` — точка входа JavaFX-приложения.

### Ключевые аннотации

* **Для REST API и обработки HTTP:** `@RestController`, `@RequestMapping`, `@GetMapping`, `@PostMapping`, `@PutMapping`, `@DeleteMapping`, `@PathVariable`, `@RequestParam`, `@RequestBody`, `@ResponseStatus`, `@ExceptionHandler`.
* **Для сериализации/десериализации JSON (Jackson):** `@JsonManagedReference`, `@JsonBackReference` (разрыв циклических ссылок при сериализации), `@JsonIgnoreProperties(ignoreUnknown = true)` (игнорирование неизвестных полей на клиенте).
* **Для БД и связей JPA:** `@Entity`, `@Table`, `@Id`, `@GeneratedValue`, `@ManyToOne`, `@OneToMany`, `@JoinColumn`.
* **Для JavaFX и безопасности:** `@FXML`, `@EnableWebSecurity`, `@EnableMethodSecurity`.

### Описание моделей данных и DTO в Spring (`springlab7`)

* **`Serviceman`** (`@Entity`, таблица `servicemen`) — основная сущность: `id`, `surname`, `name`, `patronymic`, `nationality`, `birthDate` (`LocalDate`), `position`, а также обязательные связи `@ManyToOne` с `Rank` (`@JsonManagedReference`) и `Address` (`@JsonManagedReference`).
* **`Rank`** (`@Entity`, таблица `ranks`) — справочник званий: `id`, `title`, обратная связь `@OneToMany` со списком `servicemen` (`@JsonBackReference`).
* **`Address`** (`@Entity`, таблица `addresses`) — справочник адресов: `id`, `postIndex`, `country`, `region`, `district`, `city`, `street`, `house`, `apartment`, обратная связь `@OneToMany` со списком `servicemen` (`@JsonBackReference`).
* **`ServicemanDTO`** — объект передачи данных для входящих `POST` и `PUT` запросов; вместо полных вложенных объектов содержит плоские поля (`surname`, `name`, `patronymic`, `nationality`, `birthDate`, `position`, `rankTitle`, `addressId`) и не содержит `id`.
* **`ServicemanResponseDTO`** — DTO ответа для эндпоинта `/api/servicemen/dto`, содержащий `id` и плоские поля.

### Описание моделей данных и DTO в JavaFX-приложении (`javafx-client`)

Клиентские модели являются чистыми POJO-классами (без JPA-аннотаций), помеченными `@JsonIgnoreProperties(ignoreUnknown = true)`:

* **`Serviceman`** — хранит данные, получаемые от сервера в формате JSON (`id`, ФИО, `nationality`, `LocalDate birthDate`, `position`, вложенные объекты `Rank` и `Address`).
* **`Rank`** — хранит `id` и `title`; переопределен `toString()` для отображения названия звания в `ComboBox`.
* **`Address`** — хранит `id` и адресные поля; переопределен `toString()` для читаемого отображения адреса в `TableView` и `ComboBox`.
* **`ServicemanDTO`** — упрощенный объект без `id` для сериализации в JSON при `POST` и `PUT` запросах. Содержит статический метод-конвертер `fromServiceman(Serviceman s)`, извлекающий `rankTitle` и `addressId`.

### Какие DAO из JavaFX-приложения были реализованы/изменены для работы с внешним сервисом

* **`Dao<T, ID>`** — базовый обобщенный интерфейс доступа к данным (`findById`, `findAll`, `save`, `update`, `delete`, `deleteById`).
* **`ServicemanApiDao`** (реализует `Dao<Serviceman, Long>`) — переведен с локальной работы с БД на взаимодействие с внешним REST API (`http://127.0.0.1:8080/api`) через `java.net.http.HttpClient` и Jackson `ObjectMapper` (с зарегистрированным `JavaTimeModule` и отключенным `WRITE_DATES_AS_TIMESTAMPS` для `LocalDate`):
  * `findById(Long id)` — `GET /api/servicemen/{id}`, десериализация через `mapper.readValue(..., Serviceman.class)` (возвращает `null` при коде `404`).
  * `findAll()` — `GET /api/servicemen`, десериализация JSON-массива через `new TypeReference<List<Serviceman>>() {}`.
  * `findByRank(String rankPart)` — `GET /api/servicemen?rank=...` (сборка и кодирование query-параметра через `java.net.URI` и `toASCIIString()`).
  * `save(Serviceman entity)` — преобразование в `ServicemanDTO`, сериализация через `mapper.writeValueAsString(dto)` и отправка `POST /api/servicemen` с заголовком `Content-Type: application/json`.
  * `update(Serviceman entity)` — сериализация `ServicemanDTO` в JSON и отправка `PUT /api/servicemen/{id}`.
  * `delete(Serviceman entity)` / `deleteById(Long id)` — отправка `DELETE /api/servicemen/{id}`.
  * `findAllRanks()` и `findAllAddresses()` — загрузка справочников `GET /api/ranks` и `GET /api/addresses` для выпадающих списков формы.

## Алгоритм работы

1. **Запуск серверной части (`springlab7`):** Spring Boot поднимает встроенный сервер Tomcat на порту `8080`, создает таблицы в H2 и предзаполняет их начальными данными из `data.sql`. `SecurityConfig` открывает маршруты `/api/**` для внешних клиентов.
2. **Запуск JavaFX-клиента (`javafx-client`):** при инициализации `MainController` настраивает привязку колонок `TableView` и вызывает `dao.findAll()`. `ServicemanApiDao` отправляет `GET /api/servicemen`, получает JSON-массив, парсит его через Jackson в `List<Serviceman>` и заполняет таблицу.
3. **Поиск по ID и фильтрация по званию:**
   * При вводе ID и нажатии **«Получить {id}»** отправляется `GET /api/servicemen/{id}`; найденный объект выводится в таблицу (при `404` показывается информационное сообщение).
   * При вводе части звания и нажатии **«По званию»** формируется `URI` с параметром `?rank=...`, сервер фильтрует записи через `findByRankTitleContainsIgnoreCase` и возвращает JSON-список. Кнопка **«Очистить»** сбрасывает фильтры и загружает все записи.
4. **Добавление и редактирование записи:** при нажатии **«Новый»** или **«Редактировать»** клиент загружает справочники с `/api/ranks` и `/api/addresses` и открывает `ServicemanDialog`. После заполнения и нажатия **«Сохранить»** `ServicemanApiDao` преобразует данные в `ServicemanDTO`, сериализует их в JSON (`writeValueAsString`) и отправляет `POST /api/servicemen` или `PUT /api/servicemen/{id}`. Сервер сохраняет изменения в H2, а клиент обновляет таблицу.
5. **Удаление записи:** после выбора строки и подтверждения удаления клиент отправляет `DELETE /api/servicemen/{id}`, сервер удаляет запись из БД (`204 No Content`), и таблица перезагружается.

## Запуск проекта

1. Запустить сервер Spring Boot:
   ```powershell
   cd SpringLAB7\springlab7
   .\mvnw.cmd spring-boot:run
   ```
2. Запустить JavaFX-клиент:
   ```powershell
   cd SpringLAB7\javafx-client
   .\mvnw.cmd javafx:run
   ```
