# Database — TaskFlow

This folder contains everything needed to set up the MySQL database for the
Task Management Application.

```text
database/
├── schema.sql        -- creates the database + tasks table (+ index)
├── seed.sql          -- optional sample tasks
├── docker-compose.yml-- optional: start MySQL in one command
└── README.md
```

---

## Option A — MySQL command line (recommended)

1. Make sure MySQL is installed and running.
2. From the project root, run:

```bash
mysql -u root -p < database/schema.sql
mysql -u root -p < database/seed.sql
```

The first line creates the `task_management` database and the `tasks` table.
The second line adds six demo tasks. Skip the second line if you want an empty
list.

---

## Option B — MySQL Workbench / phpMyAdmin

1. Open `database/schema.sql`, click **Execute** (⚡).
2. Open `database/seed.sql`, click **Execute**.
3. Refresh the schema list — you should see `task_management` → `tasks`.

---

## Option C — Docker (if you have Docker installed)

From this `database` folder:

```bash
docker compose up -d
```

This starts MySQL 8 on `localhost:3306` with:

- database: `task_management`
- user: `app`
- password: `app`

Then load the schema:

```bash
docker exec -i taskflow-mysql mysql -uapp -papp task_management < schema.sql
docker exec -i taskflow-mysql mysql -uapp -papp task_management < seed.sql
```

Stop it with `docker compose down`.

> If you use Docker, set these environment variables before starting the app,
> or edit `backend/src/main/resources/application-mysql.properties`:
>
> ```properties
> spring.datasource.username=app
> spring.datasource.password=app
> ```

---

## Table structure

| Column | Type | Notes |
| --- | --- | --- |
| `id` | `BIGINT` | Primary key, auto-increment |
| `title` | `VARCHAR(100)` | Required |
| `description` | `VARCHAR(255)` | Optional |
| `status` | `VARCHAR(30)` | `PENDING` or `COMPLETED` |
| `due_date` | `DATE` | Optional |
| `created_at` | `DATETIME(6)` | Set when the task is created |

---

## How the app connects

The default profile uses **H2 in-memory** so the project runs with zero setup.
To use this MySQL database, start the app with the `mysql` profile:

```bash
java -jar backend/target/task-management-app-1.0.0.jar --spring.profiles.active=mysql
```

Connection settings live in
`backend/src/main/resources/application-mysql.properties` and can be overridden
with environment variables:

| Variable | Default | Meaning |
| --- | --- | --- |
| `MYSQL_URL` | `jdbc:mysql://localhost:3306/task_management?...` | JDBC URL |
| `MYSQL_USER` | `root` | Database user |
| `MYSQL_PASSWORD` | `root` | Database password |

Example (PowerShell):

```powershell
$env:MYSQL_USER="app"
$env:MYSQL_PASSWORD="app"
java -jar backend\target\task-management-app-1.0.0.jar --spring.profiles.active=mysql
```
