package me.whereareiam.dialectica;

import me.whereareiam.dialectica.entity.EntityColumn;
import me.whereareiam.dialectica.entity.EntityTable;
import me.whereareiam.dialectica.entity.Row;
import me.whereareiam.dialectica.entity.annotation.Id;
import me.whereareiam.dialectica.entity.annotation.Length;
import me.whereareiam.dialectica.entity.annotation.Nullable;
import me.whereareiam.dialectica.entity.annotation.Table;
import me.whereareiam.dialectica.schema.Schema;
import org.jetbrains.annotations.NotNull;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * What {@link ScriptRenderer} guarantees on every dialect: a script run on an empty database
 * creates the schema, and its rows read back as the entities they were written from, also values
 * that need escaping. Each dialect runs it against a database of its own.
 */
abstract class ScriptRendererContract {
	private static final EntityTable<Note> NOTES = Dialectica.entity(Note.class);
	private static final List<Note> ROWS = List.of(
			new Note(UUID.fromString("00000000-0000-0000-0000-000000000001"), "", null, 0L, 0, false, Instant.EPOCH, null),
			new Note(
					UUID.fromString("5f1a0c7e-2b3d-4c8e-9f10-112233445566"),
					"O'Brien \\ \"quoted\" ünïcødé ✓",
					"line one\nline two\ttabbed; -- not a comment",
					Long.MAX_VALUE,
					Integer.MIN_VALUE,
					true,
					Instant.parse("2023-11-14T22:13:20.123456Z"),
					LocalDate.of(2024, 2, 29)
			)
	);

	protected abstract Connection open() throws SQLException;

	protected abstract String dialectName();

	@Test
	void writesRowsThatReadBackAsTheirEntities() throws SQLException {
		ScriptRenderer script = Dialectica.script(Dialect.named(dialectName()));
		List<String> statements = new ArrayList<>(script.session());
		statements.addAll(script.create(Schema.of(NOTES.table())));
		for (Note note : ROWS)
			statements.add(script.insert(NOTES, note));

		try (Connection connection = open()) {
			run(connection, statements);

			assertEquals(ROWS, read(connection, script.dialect()));
		}
	}

	@Test
	void findsItsDialectByName() {
		assertEquals(dialectName(), Dialect.named(dialectName().toUpperCase()).name());
	}

	private static void run(Connection connection, List<String> statements) throws SQLException {
		try (Statement statement = connection.createStatement()) {
			for (String sql : statements)
				statement.execute(sql);
		}
	}

	private static List<Note> read(Connection connection, Dialect dialect) throws SQLException {
		List<EntityColumn<Note, ?>> columns = NOTES.columns();
		List<String> names = columns.stream().map(column -> dialect.identifier(column.name())).toList();
		String sql = "SELECT " + String.join(", ", names) + " FROM " + dialect.identifier(NOTES.table().getName());

		List<Note> notes = new ArrayList<>();
		try (Statement statement = connection.createStatement(); ResultSet rows = statement.executeQuery(sql)) {
			while (rows.next()) {
				Map<EntityColumn<Note, ?>, Object> values = new HashMap<>();
				for (int index = 0; index < columns.size(); index++)
					values.put(columns.get(index), dialect.read(rows, index + 1, columns.get(index).column().getType()));

				notes.add(NOTES.create(new MapRow(values)));
			}
		}

		notes.sort(Comparator.comparing(note -> note.uniqueId().toString()));

		return notes;
	}

	/**
	 * A row of every column type, the last two of them nullable.
	 */
	@Table("dialectica_script_notes")
	public record Note(
			@Id UUID uniqueId,
			@Length(100) String title,
			@Nullable String body,
			long size,
			int priority,
			boolean pinned,
			Instant writtenAt,
			@Nullable LocalDate dueOn
	) {
	}

	private record MapRow(Map<EntityColumn<Note, ?>, Object> values) implements Row<Note> {
		@Override
		@SuppressWarnings("unchecked")
		public <V> V get(@NotNull EntityColumn<Note, V> column) {
			return (V) values.get(column);
		}
	}
}
