---
version: 6.0.0
---

# Dialectica 6.0.0 - Text as Written

Text now means the same on every database. On MySQL and MariaDB, new columns tell upper from lower case, accents and spaces at the end apart, as SQLite, H2 and PostgreSQL already did, and a `String` without `@Length` really has no limit. A new schema change, `ChangeColumn`, brings the columns of existing tables along.

## Upgrading

Nothing changes on SQLite, H2 and PostgreSQL. On MySQL and MariaDB, tables that exist stay as they are; only tables and columns created from now on are different:

| Column type | 5.x | 6.0 on MySQL | 6.0 on MariaDB |
| --- | --- | --- | --- |
| `varchar(n)` | `VARCHAR(n)` | `VARCHAR(n) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin` | `VARCHAR(n) CHARACTER SET utf8mb4 COLLATE utf8mb4_nopad_bin` |
| `text()` | `TEXT`, up to 64 KB | `LONGTEXT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin` | `LONGTEXT CHARACTER SET utf8mb4 COLLATE utf8mb4_nopad_bin` |

A project that supports MySQL or MariaDB therefore adds a migration that applies a `ChangeColumn` to each text column of its installed tables, so that they behave like new ones:

```java
Dialectica.on(connection).apply(
        new ChangeColumn("messages", ColumnDefinition.builder("message_key", ColumnType.varchar(255)).notNull().build()),
        new ChangeColumn("messages", ColumnDefinition.builder("content", ColumnType.text()).notNull().build())
);
```

- Until then, a new table cannot have a foreign key over text to a table of 5.x: MySQL and MariaDB refuse one between different collations. Foreign keys over UUIDs and numbers are not affected.
- MySQL and MariaDB refuse to change text that belongs to a foreign key: drop the foreign key first, change both columns, and add it again. Dialectica has no change for foreign keys, so the migration does that with its own SQL. Adding it fails for a row that refers to its parent in another case, such as `A` to `a`; correct those rows first.
- Queries that relied on MySQL ignoring case, such as a search for a name as a player typed it, have to compare a column that holds the name in lower case.

The same migration runs on every database: PostgreSQL and H2 set what the column already has, and SQLite, which cannot change a column, skips a change that would change nothing and throws an `UnsupportedChangeException` for any other.

A MariaDB server reached through MySQL's driver now gets MariaDB's dialect.

A third-party dialect's `SchemaRenderer` gains `column(ColumnDefinition)`, which `AnsiSchemaRenderer` had as a protected method, and `changesColumns()`. A renderer that extends `AnsiSchemaRenderer` implements `changeColumn(ChangeColumn)`; `SchemaChange` is a sealed interface with `ChangeColumn` as one more case.
