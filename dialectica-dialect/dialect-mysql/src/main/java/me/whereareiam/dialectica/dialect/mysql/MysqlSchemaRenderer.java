package me.whereareiam.dialectica.dialect.mysql;

import me.whereareiam.dialectica.Dialect;
import me.whereareiam.dialectica.common.dialect.AnsiSchemaRenderer;
import me.whereareiam.dialectica.schema.change.ChangeColumn;
import me.whereareiam.dialectica.schema.change.DropIndex;
import me.whereareiam.dialectica.schema.type.ColumnType;
import org.jetbrains.annotations.NotNull;

/**
 * Renders MySQL's schema SQL. MySQL keeps index names per table and stores UUIDs as
 * {@code CHAR(36)}. Text columns name their collation, because the server's default ignores case and
 * accents, and unlimited text is {@code LONGTEXT}, because {@code TEXT} ends at 64 KB. MySQL accepts the default of unlimited text only as an expression, so that default is written in
 * parentheses, which needs MySQL 8.0.13 or newer.
 */
public class MysqlSchemaRenderer extends AnsiSchemaRenderer {
	/**
	 * Creates the renderer of a dialect.
	 *
	 * @param dialect dialect whose SQL is rendered
	 */
	public MysqlSchemaRenderer(@NotNull Dialect dialect) {
		super(dialect);
	}

	@Override
	protected @NotNull String type(@NotNull ColumnType type) {
		if (type instanceof ColumnType.UuidType) return "CHAR(36)";
		if (type instanceof ColumnType.VarcharType varchar) return "VARCHAR(" + varchar.length() + ")" + exactly();
		if (type instanceof ColumnType.TextType) return "LONGTEXT" + exactly();
		if (type instanceof ColumnType.BigintType) return "BIGINT";
		if (type instanceof ColumnType.IntegerType) return "INT";
		if (type instanceof ColumnType.BoolType) return "BOOLEAN";
		if (type instanceof ColumnType.InstantType) return "DATETIME(6)";
		if (type instanceof ColumnType.DateType) return "DATE";

		throw new IllegalArgumentException("Unknown column type " + type);
	}

	/**
	 * Returns the collation that compares text as it is written. Unlike {@code utf8mb4_bin}, it also
	 * counts spaces at the end.
	 *
	 * @return a collation of {@code utf8mb4}
	 */
	protected @NotNull String exactCollation() {
		return "utf8mb4_0900_bin";
	}

	@Override
	protected @NotNull String changeColumn(@NotNull ChangeColumn change) {
		return "ALTER TABLE " + identifier(change.getTable()) + " MODIFY COLUMN " + column(change.getColumn());
	}

	@Override
	protected @NotNull String dropIndex(@NotNull DropIndex change) {
		return "DROP INDEX " + identifier(change.getIndex()) + " ON " + identifier(change.getTable());
	}

	@Override
	protected @NotNull String defaultValue(@NotNull ColumnType type, @NotNull Object value) {
		String literal = super.defaultValue(type, value);

		return type instanceof ColumnType.TextType ? "(" + literal + ")" : literal;
	}

	private String exactly() {
		return " CHARACTER SET utf8mb4 COLLATE " + exactCollation();
	}
}
