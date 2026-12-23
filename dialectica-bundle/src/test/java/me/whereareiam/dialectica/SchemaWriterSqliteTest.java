package me.whereareiam.dialectica;

import me.whereareiam.dialectica.exception.UnsupportedChangeException;
import me.whereareiam.dialectica.schema.ColumnDefinition;
import me.whereareiam.dialectica.schema.Schema;
import me.whereareiam.dialectica.schema.TableDefinition;
import me.whereareiam.dialectica.schema.change.ChangeColumn;
import me.whereareiam.dialectica.schema.change.DropColumn;
import me.whereareiam.dialectica.schema.type.ColumnType;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Runs the {@link SchemaWriterContract} on an in-memory SQLite database.
 */
class SchemaWriterSqliteTest extends SchemaWriterContract {
	@Override
	protected Connection open() throws SQLException {
		return DriverManager.getConnection("jdbc:sqlite::memory:");
	}

	@Override
	protected String identicaDatabaseType() {
		return "SQLITE";
	}

	@Override
	protected String typeName(ColumnType type) {
		if (type instanceof ColumnType.VarcharType) return "VARCHAR";
		if (type instanceof ColumnType.UuidType || type instanceof ColumnType.TextType) return "TEXT";

		return "INTEGER";
	}

	@Test
	@Override
	void changesTypeDefaultAndNullabilityOfAColumn() throws SQLException {
		SchemaWriter writer = Dialectica.on(connection);
		writer.create(Schema.of(ACCOUNTS));
		ColumnDefinition longer = ColumnDefinition.builder("username", ColumnType.varchar(80)).notNull().build();
		ColumnDefinition optional = ColumnDefinition.builder("username", ColumnType.varchar(64)).build();
		ColumnDefinition defaulted = ColumnDefinition.builder("username", ColumnType.varchar(64)).notNull().defaultValue("nobody").build();

		for (ColumnDefinition column : List.of(longer, optional, defaulted))
			assertThrows(UnsupportedChangeException.class, () -> writer.apply(new ChangeColumn("dialectica_accounts", column)));
	}

	@Test
	void skipsTheChangeOfAColumnThatIsDeclaredSoAlready() throws SQLException {
		TableDefinition preferences = Dialectica.entity(Preference.class).table();
		SchemaWriter writer = Dialectica.on(connection);
		writer.create(Schema.of(preferences));

		for (ColumnDefinition column : preferences.getColumns())
			writer.apply(new ChangeColumn("dialectica_preferences", column));
	}

	@Test
	void refusesToDropAColumnThatAKeyOrAnIndexCovers() throws SQLException {
		SchemaWriter writer = Dialectica.on(connection);
		writer.create(Schema.of(ACCOUNTS, LINKS));

		assertThrows(UnsupportedChangeException.class, () -> writer.apply(new DropColumn("dialectica_links", "external_id")));
		assertThrows(UnsupportedChangeException.class, () -> writer.apply(new DropColumn("dialectica_links", "unique_id")));
		assertThrows(UnsupportedChangeException.class, () -> writer.apply(new DropColumn("dialectica_accounts", "username")));
		assertThrows(UnsupportedChangeException.class, () -> writer.apply(new DropColumn("dialectica_accounts", "unique_id")));
	}
}
