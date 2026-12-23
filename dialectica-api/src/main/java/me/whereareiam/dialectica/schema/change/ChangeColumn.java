package me.whereareiam.dialectica.schema.change;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;
import me.whereareiam.dialectica.schema.ColumnDefinition;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;

/**
 * Gives an existing column the type, default and nullability of a definition and keeps its values,
 * keys and indexes. The database has to be able to convert every value it holds.
 * <pre>{@code
 * new ChangeColumn("messages", ColumnDefinition.builder("content", ColumnType.text()).notNull().build())
 * }</pre>
 * SQLite cannot change a column without rebuilding the table, so there the column has to have the
 * definition already. MySQL and MariaDB refuse to change text that belongs to a foreign key.
 */
@Getter
@ToString
@EqualsAndHashCode
public final class ChangeColumn implements SchemaChange {
	/**
	 * Name of the table that has the column.
	 */
	private final @NotNull String table;

	/**
	 * What the column of that name becomes.
	 */
	private final @NotNull ColumnDefinition column;

	/**
	 * Creates the change.
	 *
	 * @param table  name of the table that has the column
	 * @param column what the column of that name becomes
	 */
	public ChangeColumn(@NotNull String table, @NotNull ColumnDefinition column) {
		this.table = Objects.requireNonNull(table, "table");
		this.column = Objects.requireNonNull(column, "column");
	}
}
