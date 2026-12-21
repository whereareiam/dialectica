package me.whereareiam.dialectica;

import org.junit.jupiter.api.Tag;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Runs the {@link ScriptRendererContract} on MySQL in a container.
 */
@Tag("database-container")
@Testcontainers
class ScriptRendererMysqlTest extends ScriptRendererContract {
	@Container
	private static final MySQLContainer<?> DATABASE = new MySQLContainer<>("mysql:8.4");

	@Override
	protected Connection open() throws SQLException {
		Connection connection = DriverManager.getConnection(DATABASE.getJdbcUrl(), DATABASE.getUsername(), DATABASE.getPassword());
		try (Statement statement = connection.createStatement()) {
			// A server that reads backslashes as they are: the script's session has to undo it.
			statement.execute("SET SESSION sql_mode = CONCAT(@@SESSION.sql_mode, ',NO_BACKSLASH_ESCAPES')");
		}

		return connection;
	}

	@Override
	protected String dialectName() {
		return "MySQL";
	}
}
