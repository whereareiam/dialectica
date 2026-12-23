package me.whereareiam.dialectica.dialect.postgresql;

import me.whereareiam.dialectica.Dialect;
import me.whereareiam.dialectica.common.dialect.AnsiSchemaRenderer;
import me.whereareiam.dialectica.schema.ColumnDefinition;
import me.whereareiam.dialectica.schema.change.ChangeColumn;
import me.whereareiam.dialectica.schema.type.ColumnType;
import org.jetbrains.annotations.NotNull;

/**
 * Renders PostgreSQL's SQL.
 */
public final class PostgresqlSchemaRenderer extends AnsiSchemaRenderer {
	/**
	 * Creates the renderer of a dialect.
	 *
	 * @param dialect dialect whose SQL is rendered
	 */
	public PostgresqlSchemaRenderer(@NotNull Dialect dialect) {
		super(dialect);
	}

	@Override
	protected @NotNull String type(@NotNull ColumnType type) {
		if (type instanceof ColumnType.UuidType) return "UUID";
		if (type instanceof ColumnType.VarcharType varchar) return "VARCHAR(" + varchar.length() + ")";
		if (type instanceof ColumnType.TextType) return "TEXT";
		if (type instanceof ColumnType.BigintType) return "BIGINT";
		if (type instanceof ColumnType.IntegerType) return "INTEGER";
		if (type instanceof ColumnType.BoolType) return "BOOLEAN";
		if (type instanceof ColumnType.InstantType) return "TIMESTAMP WITH TIME ZONE";
		if (type instanceof ColumnType.DateType) return "DATE";

		throw new IllegalArgumentException("Unknown column type " + type);
	}

	// The old default is dropped first, because PostgreSQL may be unable to convert it to the new type.
	@Override
	protected @NotNull String changeColumn(@NotNull ChangeColumn change) {
		ColumnDefinition column = change.getColumn();
		String alter = "ALTER COLUMN " + identifier(column.getName());
		String statement = "ALTER TABLE " + identifier(change.getTable())
				+ " " + alter + " DROP DEFAULT"
				+ ", " + alter + " TYPE " + type(column.getType());
		if (column.getDefaultValue() != null)
			statement += ", " + alter + " SET DEFAULT " + defaultValue(column.getType(), column.getDefaultValue());

		return statement + ", " + alter + (column.isNullable() ? " DROP" : " SET") + " NOT NULL";
	}
}
