![Travel Bus in scenic mountainous landscape](https://images.unsplash.com/photo-1544620347-c4fd4a3d5957?q=80&w=1469&auto=format&fit=crop&ixlib=rb-4.1.0&ixid=NHwxMjA3fDA%3D)

# Bus Management System

This project is a simple Bus Management System written in Java using Spring Boot.

The app uses a simple Layered Architecture following the Controller-Service-Repository Pattern, featuring a fully functional MVC web interface built with Thymeleaf.


## System Architecture and Implementation

### Backend Infrastructure

- **The `Identifiable` Interface:** When building our models, we decided to create an `Identifiable` interface. This ensures all entities are accessed consistently by their ID and allows us to use Java Generics across the application.
- **Generic Base Classes:** Each Service and Controller inherits from a generic base class (`BaseService`, `BaseController`). This encapsulates common CRUD operations and drastically reduces boilerplate code. 
- **Single Responsibility Principle:** We explicitly maintain one Service and one Controller for each data type. This guarantees that each controller is concerned with traffic from exactly one domain. Each Service interacts only with the generic `IRepository<T>` interface for its model (e.g. `IRepository<Bus>`) to respect the dependency inversion principle.
- **CRUD validations:** All CRUD validations are done in the Service layer. If for a certain validation information about other models is needed, their services are called up in the validating service.
- **Repository Structure:** Services depend only on the generic `IRepository<T>` interface. It has three generic implementations: `InMemoryRepository<T>`, `InFileRepository<T>` and `SqlRepository<T>`. For each storage mode, one `@Configuration` class (`MemoryRepositoryConfig`, `FileRepositoryConfig`, `SqlRepositoryConfig`) creates one repository bean per entity, and the active Spring profile decides which of these classes runs.


### Frontend & MVC Routing
* **Thymeleaf Integration:** The `@Controller` layer dynamically renders HTML templates. We developed a generic form-binding system where the `BaseController` automatically passes empty entity templates (e.g., `new Bus()`) to frontend views to ensure seamless object binding (`th:object`) and data submission.
* **UI Design:** The system features a custom 2000s-style instrument panel UI, utilizing modular Thymeleaf fragments to dynamically generate navigation and action bars across all entity views.

<p align="center">
  <img src="docs/images/dashboard.png" width="45%" alt="Bus Form Interface">
  <img src="docs/images/app-photo.png" width="50%" alt="Bus Form Interface">
  <img src="docs/images/app-photo2.png" width="45%" alt="Retro Dashboard Home">
  <img src="docs/images/app-photo3.png" width="45%" alt="Retro Dashboard Home">
</p>


### Prerequisites
* **JDK 17 or newer.** Maven does not need to be installed: the Maven wrapper (`mvnw`, `mvnw.cmd`) is included and downloads the right version on first use.
* **Docker** is needed only for the `mysql` profile. The `memory` and `file` profiles run without it.

The app then runs at `http://localhost:8080`. The profile picker web page described below opens.
MySQL loads the JSON data only into empty tables. When running MySql for the first time run `docker compose up -d`. 
After an older run, if the JSON files were run, remove the database volume with `docker compose down -v`, then run `docker compose up -d` again.

### Running the Application
The storage mode is selected with a **Spring profile** when the application starts:

| Profile | Behaviour |
|---|---|
| `mysql` | Data is stored in a MySQL database. Start it first with `docker compose up -d`. Hibernate creates or updates the tables (`ddl-auto=update`), and on the first start, while all tables are empty, `MysqlDataSeeder` loads the JSON files. |
| `file` | Data is loaded from the JSON files in `src/main/resources/data/`, and every change made in the UI is written back to them, so it survives a restart. |
| `memory` | Data lives only in memory. Every start loads the same initial data from the JSON files; changes are lost on restart and the files are never modified. |

There is no default profile. If none is given, the application first opens a **profile picker page** at `http://localhost:8080` (the console prints this link). Clicking *In memory*, *JSON files* or *MySQL* starts the real application with that profile, and the browser switches to the dashboard by itself. If the start fails (for example MySQL is not running), the picker comes back and shows the error, so another profile can be chosen.

How it works (`launcher` package):

* `ProfileLauncher` is a small Spring Boot app with its own profile, `launcher`. It scans only the `launcher` package, so no repositories, services or database start. Its classes carry `@Profile("launcher")`, so the real app, which scans everything, skips them.
* `LauncherController` serves the picker page (`templates/launcher/choose.html`). The click is passed back to `main` through `ProfileChoice`. `main` then closes the picker, which frees port 8080, and starts the real app with the chosen profile.
* The "starting" page (`templates/launcher/starting.html`) keeps checking `/`. When the real app answers there, it opens the dashboard.
* The chosen profile is remembered for devtools restarts, so code changes during development reload the app without showing the picker again.

To skip the picker, give the profile up front: `--spring.profiles.active=memory`, the `SPRING_PROFILES_ACTIVE` environment variable, or the active profile in the IntelliJ run configuration.

### Repository Layer

```mermaid
classDiagram
    direction TB
    class IRepository~T~ {
        <<interface>>
        +create(T) T
        +update(T) T
        +findById(String) Optional~T~
        +findAll() List~T~
        +existsById(String) boolean
        +delete(String)
    }
    class InMemoryRepository~T~ {
        #storage LinkedHashMap
    }
    class InFileRepository~T~ {
        -file File
        -load()
        -saveToFile()
    }
    class SqlRepository~T~ {
        #jpaRepository JpaRepository
    }
    class MemoryRepositoryConfig {
        <<profile memory>>
    }
    class FileRepositoryConfig {
        <<profile file>>
    }
    class SqlRepositoryConfig {
        <<profile mysql>>
    }
    IRepository <|.. InMemoryRepository
    InMemoryRepository <|-- InFileRepository
    IRepository <|.. SqlRepository
    MemoryRepositoryConfig ..> InMemoryRepository : creates 9 beans
    FileRepositoryConfig ..> InFileRepository : creates 9 beans
    SqlRepositoryConfig ..> SqlRepository : creates 9 beans
    BusService --> IRepository : uses IRepository~Bus~
```

* **One generic interface:** `IRepository<T>` defines all CRUD operations. `save` was split into `create` and `update`, and `findById` returns an `Optional`. The per-entity interfaces (`BusRepository`, …) were removed, because they had no methods of their own: services now receive `IRepository<Bus>` directly, and Spring injects the right implementation by its generic type.
* **`InMemoryRepository<T>`:** A normal generic class (no longer abstract) that implements every CRUD operation once for all entities. Data is kept in a `LinkedHashMap` (stable order), and all methods are `synchronized` because one repository object is shared by all web requests.
* **`InFileRepository<T>` extends `InMemoryRepository<T>`:** A file repository is the in-memory repository plus persistence. Its constructor receives the `JsonMapper`, the data folder, the file name and the entity class. It reads its JSON file once at startup (checking that every ID is present and unique) and rewrites the file after every `create`, `update` and `delete`.
* **`SqlRepository<T>`:** An adapter that wraps a Spring Data `JpaRepository<T, String>` and translates our interface into JPA calls (`create`/`update` → `save`, `delete` → `deleteById`). Spring Data generates the JPA interfaces (`BusJpaRepository`, …) at runtime. They are declared package-private inside `SqlRepositoryConfig.java` because no other class uses them.
* **Configuration classes instead of one class per entity:** The 18 per-entity classes (`InMemoryBusRepository`, `InFileBusRepository`, …) were almost empty, so they were replaced by three `@Configuration` classes. Each one has a `@Profile` and nine `@Bean` methods that return `IRepository<Entity>`, for example `return new InFileRepository<>(mapper, dataDir, "bus.json", Bus.class);`. Spring matches each bean to its service by the generic type. Adding a new entity now means adding one bean method per configuration class.

### Data Files and Initial Data
* **JSON files:** `src/main/resources/data/` contains one file per entity (`bus.json`, `bus-station.json`, `route.json`, `bus-trip.json`, `driver.json`, `trip-manager.json`, `passenger.json`, `ticket.json`, `duty-assignment.json`). Each file is a JSON array with at least 10 valid records whose references all point to existing records.
* **IDs:** `Identifiable` now has `setId(String)` and all IDs are Strings. IDs are random UUIDs; they are never typed in or shown in the UI.
* **Relationships are stored once:** A relationship is saved only as the ID on the "many" side (e.g. `Ticket.tripId`). The list attributes from the UML (`BusTrip.tickets`, `Driver.assignments`, …) stay in the models but are marked `@JsonIgnore`, so the same relationship is never stored twice. The lists can always be rebuilt from the saved IDs, so nothing is lost on restart.
* **Memory mode:** `config/MemoryDataSeeder` is a `CommandLineRunner` active only in the `memory` profile. On every start it reads the JSON files from the classpath and stores each record through `IRepository.create(...)`, in dependency order. It never writes anything back.

### Services and Controllers
* **Labels:** Each service defines how its entities are shown to the user (`label(...)`), e.g. a bus by its registration number. `RouteService` builds "Origin → Destination" from the station names, and `BusTripService` adds the start time to the route name. `labels()` returns an *ID → name* map that the pages use to show names instead of IDs.
* **Routes:** `BaseController` now provides all CRUD routes for every entity:

| Route | Purpose |
|---|---|
| `GET /bus` | List |
| `GET /bus/new` | Form for a new object |
| `POST /bus` | Create |
| `GET /bus/{id}` | Details |
| `GET /bus/{id}/edit` | Form for editing |
| `POST /bus/{id}` | Update |
| `POST /bus/{id}/delete` | Delete |

* **Reference data:** Controllers whose entities reference others (`RouteController`, `BusTripController`, `TicketController`, `DutyAssignmentController`) override the `addReferenceData` hook to add the label maps of the referenced entities.
* **Feedback:** After a successful create, update or delete, the list page shows a green banner naming the object (e.g. "Bus CJ-12-ABC was created."). A refused action shows a red banner with the reason. A nav bar with all nine sections sits at the top of every list, form and details page.

### Sorting and Filtering
* **One form per list page:** Above each table there is one form with the entity's filters, a *Sort by* dropdown and the order (ascending/descending). It is sent with `GET`, so filters and sort travel together in the URL (e.g. `/bus?status=Active&minCapacity=40&sort=capacity&dir=desc`), the chosen values stay selected after *Apply*, and *Reset* goes back to the plain list. Every filter is optional; min/max pairs may be filled on one side only.
* **Filter classes:** Each entity has a filter class in the `filter` package (`BusFilter`, `RouteFilter`, …) whose fields are the form fields. All of them extend `BaseFilter`, which holds the selected sort (`sort`, `dir`). `BaseController<T, F extends BaseFilter>` receives the filled-in filter in `getAll(...)`; Spring creates the right class (e.g. `BusFilter` for `BusController`) from the generic type. A value that cannot be read (e.g. letters in a number field) is ignored and named in a red banner instead of causing an error page.
* **Names, not IDs, in filter URLs:** Dropdowns that pick another entity (trip on tickets, origin/destination on routes, staff on duty assignments) send its name, so the URL reads `/route?origin=Cluj+Central` rather than a UUID. The names come from `BaseService.distinctLabels()`, which keeps them unique: entities sharing a name get a detail in brackets from `labelDetail` (a station's city, a trip's bus, a trip manager's employee code), and any that still collide get ` #2`, ` #3`… The matcher compares each entity's distinct name with the one in the filter. A bookmarked name that no longer exists, or that became ambiguous later, matches nothing.
* **Generic search in `BaseService`:** `search(filter)` loads `findAll()`, keeps the entities that pass `matcher(filter)` and sorts them with the comparator chosen from `sortFields()`. Each service overrides only these two methods. Counts used by filters and columns (trips per route, tickets per trip or passenger, duty assignments per staff member) are computed once per search.
* **Same in all storage modes:** Because `search` works on `findAll()` of the generic `IRepository<T>`, sorting and filtering behave identically with the `memory`, `file` and `mysql` profiles.


## Authors

- [Dan Bărăian](https://www.github.com/CodingGoose)
- [Andrei Foltiș](https://www.github.com/andrei-foltis)

