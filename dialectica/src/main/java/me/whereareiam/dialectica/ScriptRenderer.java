package me.whereareiam.dialectica;

import me.whereareiam.dialectica.entity.EntityColumn;
import me.whereareiam.dialectica.entity.EntityTable;
import me.whereareiam.dialectica.schema.Schema;
import me.whereareiam.dialectica.schema.TableDefinition;
import me.whereareiam.dialectica.schema.change.CreateTable;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Writes a schema and rows of entities down as SQL of one dialect, without a connection: a script
 * to be run on a new database of that kind, by a person or a tool.
 * <pre>{@code
 * ScriptRenderer script = Dialectica.script(Dialect.named("PostgreSQL"));
 * List<String> statements = new ArrayList<>(script.session());
 * statements.addAll(script.create(Schema.of(accounts.table())));
 * statements.add(script.insert(accounts, account));
 * }</pre>
 * Values are written as the dialect's {@linkplain Dialect#literal literals}, so the script holds
 * them as the database stores them; the {@link #session() session statements} come first so the
 * database reads them as written.
 */
public final class ScriptRenderer {
	private final Dialect dialect;

	ScriptRenderer(@NotNull Dialect dialect) {
		this.dialect = dialect;
	}

	/**
	 * Returns the statements a script starts with, so that the database reads its literals as
	 * written: the dialect's {@link Dialect#scriptSession() script session}.
	 *
	 * @return the statements, none when the dialect needs none
	 */
	public @NotNull List<String> session() {
		return dialect.scriptSession();
	}

	/**
	 * Writes the creation of a schema's tables, with their indexes. A table comes after the tables
	 * of the same schema it references; the statements create the tables and fail where one exists.
	 *
	 * @param schema schema to create
	 * @return the statements, in order
	 * @throws IllegalArgumentException when tables of the schema reference each other in a cycle
	 */
	public @NotNull List<String> create(@NotNull Schema schema) {
		List<String> statements = new ArrayList<>();
		for (TableDefinition table : SchemaOrder.of(Objects.requireNonNull(schema, "schema")))
			statements.addAll(dialect.schemaRenderer().render(new CreateTable(table)));

		return statements;
	}

	/**
	 * Writes the insert of an entity's row, with every column.
	 *
	 * @param table  the entity's table
	 * @param entity entity to insert
	 * @param <T>    entity type
	 * @return the statement
	 */
	public <T> @NotNull String insert(@NotNull EntityTable<T> table, @NotNull T entity) {
		Objects.requireNonNull(entity, "entity");
		List<String> literals = new ArrayList<>();
		for (EntityColumn<T, ?> column : table.columns())
			literals.add(dialect.literal(column.column().getType(), column.get(entity)));

		return dialect.statementRenderer().insert(table.table(), literals);
	}

	/**
	 * Returns the dialect this renderer writes.
	 *
	 * @return the dialect
	 */
	public @NotNull Dialect dialect() {
		return dialect;
	}
}
