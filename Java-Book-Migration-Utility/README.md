# Java Book Migration Utility

A Java 17 + Maven utility that migrates legacy MySQL book records from `old_books` into a normalized `books` table using JDBC batch inserts.

## Features

- Connects independently to source and target databases.
- Reads records from `old_books`.
- Splits `author` into `author_first_name` and `author_last_name`.
- Uses `PreparedStatement`, `addBatch()` and `executeBatch()`.
- Processes records in batches of 500.
- Commits the target transaction on success and rolls it back on failure.
- Logs batch progress and the final transferred row count.
- Includes JUnit tests for author-name transformation.

## Requirements

- JDK 17+
- Maven 3.8+
- MySQL 8.x or compatible server

## Expected source schema

`old_books(id BIGINT PRIMARY KEY, title VARCHAR(255), author VARCHAR(255), published_year INT NULL, isbn VARCHAR(32))`

## Expected target schema

`books(id BIGINT PRIMARY KEY, title VARCHAR(255), author_first_name VARCHAR(120), author_last_name VARCHAR(180), published_year INT NULL, isbn VARCHAR(32))`

Run `sql/source_schema.sql` on the source database and `sql/target_schema.sql` on the target database. These scripts create sample source records too.

> Important: The screenshot does not specify exact column names or SQL types. This implementation uses the schemas documented above. If SkillPilot provides a different schema, update the SELECT/INSERT statements in `BookMigrationService.java` and the SQL scripts to match it exactly.

## Configure database connections

The application reads credentials from environment variables. Do not put real passwords in GitHub.

Windows PowerShell example:

```powershell
$env:SOURCE_DB_URL="jdbc:mysql://localhost:3306/legacy_library"
$env:SOURCE_DB_USER="root"
$env:SOURCE_DB_PASSWORD="your_source_password"
$env:TARGET_DB_URL="jdbc:mysql://localhost:3306/new_library"
$env:TARGET_DB_USER="root"
$env:TARGET_DB_PASSWORD="your_target_password"
```

If both databases are on one MySQL server, use separate database names in the URLs.

## Build, test, and run

```bash
mvn clean test
mvn clean package
mvn exec:java
```

## Author-name mapping

The first whitespace-separated token becomes the first name; all remaining tokens become the last name.

- `Jane Austen` -> `Jane` / `Austen`
- `Mary Ann Evans` -> `Mary` / `Ann Evans`
- `Plato` -> `Plato` / empty string
- null or blank -> empty / empty

This is an explicit simple mapping rule. Change it if the assignment specifies a different rule.

## Operational notes

- Source IDs are preserved. The target table must not already contain conflicting IDs.
- This is intended as a one-time migration. A second run against the same target data will hit primary-key conflicts and roll back.
- The source query is ordered by ID.
- Batch size is 500.
- Database credentials are not hard-coded.

## Project layout

```text
Java-Book-Migration-Utility/
├── pom.xml
├── README.md
├── sql/
│   ├── source_schema.sql
│   └── target_schema.sql
└── src/
    ├── main/java/com/skillpilot/migration/
    │   ├── AuthorName.java
    │   ├── Book.java
    │   ├── BookMigrationApplication.java
    │   ├── BookMigrationService.java
    │   ├── DatabaseConfig.java
    │   └── DatabaseConnectionFactory.java
    └── test/java/com/skillpilot/migration/
        └── AuthorNameTest.java
```
