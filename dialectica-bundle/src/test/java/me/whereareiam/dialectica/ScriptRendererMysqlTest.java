package me.whereareiam.dialectica;

import org.junit.jupiter.api.Tag;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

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
		return DriverManager.getConnection(DATABASE.getJdbcUrl(), DATABASE.getUsername(), DATABASE.getPassword());
	}

	@Override
	protected String dialectName() {
		return "MySQL";
	}
}
