# TaskFlow — Task Management Application

A simple, full-stack **Task Management Application** built as the internship project
described in the report: **Java 17 · Spring Boot · Spring MVC · Spring Data JPA ·
Hibernate · Thymeleaf · MySQL · Maven**.

It supports full **CRUD** (create, view, update, delete), task completion tracking
with **Pending / Completed** status, due dates, search, filters and a small
dashboard. The UI is custom, responsive and does not depend on any CDN, so it
works offline.

The project is split into three clearly separated parts:

```text
task-management-app/
├── frontend/     -- Thymeleaf templates + CSS/JS/icons (the UI)
├── backend/      -- Spring Boot Java source, Maven build, config
├── database/     -- MySQL schema, seed data and setup docs
├── docs/         -- screenshots for the report
├── .vscode/      -- run/debug configurations
└── README.md
```

---

## Features

| Feature | Description |
| --- | --- |
| Add task | Title, description, due date and status through a validated form |
| View tasks | Dashboard with task list, due dates and status badges |
| Update task | Edit any task and save the changes |
| Delete task | Delete a task with a confirmation prompt |
| Complete / reopen | One-click status toggle |
| Dashboard stats | Total, pending, completed and overdue counts |
| Search & filter | Search by title/description; filter by status |
| Validation | Server-side validation with inline error messages |
| Responsive UI | Works on desktop, tablet and phone |
| Zero-setup database | H2 in-memory database by default |
| MySQL profile | Switch to MySQL with one command |
| Tests | Service and controller tests with JUnit 5 / MockMvc |

---

## Screenshots

| Dashboard | Add task |
| --- | --- |
| ![Dashboard](docs/screenshots/dashboard.png) | ![Add task](docs/screenshots/add-task.png) |

| Edit task | Mobile view |
| --- | --- |
| ![Edit task](docs/screenshots/edit-task.png) | ![Mobile view](docs/screenshots/mobile.png) |

---

## How the three parts work together

- **frontend/** holds the real Thymeleaf templates (`frontend/templates`) and
  static assets (`frontend/static`: CSS, JS, Bootstrap Icons).
- **backend/** holds the Java code, `pom.xml` and configuration.
- During the Maven build, the backend copies `../frontend/templates` into
  `templates/` and `../frontend/static` into `static/` inside the JAR. So the UI
  stays in its own folder but is still served by Spring Boot.
- **database/** holds the MySQL SQL scripts. The default H2 profile needs no
  database at all, and the `mysql` profile uses these scripts.

---

## Quick start (no database installation)

Requirements: **JDK 17+** and **Maven 3.8+**.

From the **project root**:

```bash
mvn -f backend/pom.xml spring-boot:run
```

Or change into the backend folder:

```bash
cd backend
mvn spring-boot:run
```

Open <http://localhost:8080>.

The app starts with an in-memory H2 database and six demo tasks so the dashboard
is not empty. Data is reset whenever the application restarts.

Optional — inspect the database at <http://localhost:8080/h2-console>:

- **JDBC URL:** `jdbc:h2:mem:taskdb`
- **User:** `sa`
- **Password:** *(leave empty)*

---

## Run with MySQL

1. Create the database and table (see `database/README.md` for details):

   ```bash
   mysql -u root -p < database/schema.sql
   mysql -u root -p < database/seed.sql   # optional sample data
   ```

2. Set your MySQL credentials in
   `backend/src/main/resources/application-mysql.properties` (defaults are
   `root` / `root`), or use environment variables `MYSQL_USER` / `MYSQL_PASSWORD`.

3. Run with the `mysql` profile:

   ```bash
   mvn -f backend/pom.xml spring-boot:run -Dspring-boot.run.profiles=mysql
   ```

Hibernate creates or updates the `tasks` table automatically
(`spring.jpa.hibernate.ddl-auto=update`) in the `task_management` database.

---

## Build a runnable JAR

From the **project root**:

```bash
mvn -f backend/pom.xml clean package
java -jar backend/target/task-management-app-1.0.0.jar
```

With MySQL:

```bash
java -jar backend/target/task-management-app-1.0.0.jar --spring.profiles.active=mysql
```

---

## Run the tests

```bash
mvn -f backend/pom.xml test
```

---

## Run in VS Code

1. Install the **Extension Pack for Java** and the **Spring Boot Extension Pack**
   (VS Code also suggests them from `.vscode/extensions.json`).
2. Open the **project root** folder:
   **File → Open Folder → `task-management-app`**.
3. Wait for the Java/Maven import to finish. VS Code finds the nested project at
   `backend/pom.xml`. The status bar should show **Java: Ready**.
4. If VS Code asks which JDK to use, choose **JDK 17**
   (or run **Java: Configure Java Runtime** from the Command Palette).
5. Open **Run and Debug** (`Ctrl+Shift+D`), choose
   **Run Task Manager (H2)**, and press the green play button.
6. Open <http://localhost:8080>.

`launch.json` also contains **Run Task Manager (MySQL)** for the MySQL profile.
To run tests, use the **Testing** sidebar or `mvn -f backend/pom.xml test` in the
terminal.

---

## Project structure

```text
task-management-app/
├── .vscode/
│   ├── extensions.json
│   ├── launch.json
│   └── settings.json
├── backend/
│   ├── pom.xml
│   └── src/
│       ├── main/
│       │   ├── java/com/sitaram/taskmanager/
│       │   │   ├── TaskManagerApplication.java
│       │   │   ├── config/DataSeeder.java
│       │   │   ├── controller/
│       │   │   │   ├── GlobalExceptionHandler.java
│       │   │   │   └── TaskController.java
│       │   │   ├── model/
│       │   │   │   ├── Task.java
│       │   │   │   └── TaskStatus.java
│       │   │   ├── repository/TaskRepository.java
│       │   │   └── service/
│       │   │       ├── TaskService.java
│       │   │       ├── TaskStats.java
│       │   │       └── TaskNotFoundException.java
│       │   └── resources/
│       │       ├── application.properties
│       │       └── application-mysql.properties
│       └── test/
│           ├── java/com/sitaram/taskmanager/
│           │   ├── TaskManagerApplicationTests.java
│           │   ├── controller/TaskControllerTest.java
│           │   └── service/TaskServiceTest.java
│           └── resources/application.properties
├── frontend/
│   ├── templates/
│   │   ├── fragments.html
│   │   ├── index.html
│   │   ├── task-form.html
│   │   └── error/404.html
│   └── static/
│       ├── css/style.css
│       ├── js/app.js
│       └── vendor/bootstrap-icons/
├── database/
│   ├── schema.sql
│   ├── seed.sql
│   ├── docker-compose.yml
│   └── README.md
├── docs/screenshots/
└── README.md
```

### Layered architecture

1. **Presentation** — `frontend/templates` (Thymeleaf) + `frontend/static` (CSS/JS).
2. **Controller** — `TaskController` handles browser requests.
3. **Service** — `TaskService` contains the business logic.
4. **Repository** — `TaskRepository` extends `JpaRepository`, backed by Hibernate.
5. **Database** — H2 (default) or MySQL (`mysql` profile) with SQL in `database/`.

### Database table

```sql
CREATE TABLE tasks (
    id          BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    title       VARCHAR(100) NOT NULL,
    description VARCHAR(255),
    status      VARCHAR(30)  NOT NULL,
    due_date    DATE,
    created_at  DATETIME(6)  NOT NULL
);
```

Full script: [`database/schema.sql`](database/schema.sql).

---

## Routes

| Method | URL | Action |
| --- | --- | --- |
| GET | `/` | Dashboard (supports `?q=` and `?status=`) |
| GET | `/tasks/new` | Add-task form |
| POST | `/tasks` | Create task |
| GET | `/tasks/{id}/edit` | Edit form |
| POST | `/tasks/{id}` | Update task |
| POST | `/tasks/{id}/toggle` | Pending ↔ Completed |
| POST | `/tasks/{id}/delete` | Delete task |
