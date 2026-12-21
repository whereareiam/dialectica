package me.whereareiam.dialectica;

import org.junit.jupiter.api.Tag;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Runs the {@link ScriptRendererContract} on PostgreSQL in a container.
 */
@Tag("database-container")
@Testcontainers
class ScriptRendererPostgresqlTest extends ScriptRendererContract {
	@Container
	private static final PostgreSQLContainer<?> DATABASE = new PostgreSQLContainer<>("postgres:18.1");

	@Override
	protected Connection open() throws SQLException {
		return DriverManager.getConnection(DATABASE.getJdbcUrl(), DATABASE.getUsername(), DATABASE.getPassword());
	}

	@Override
	protected String dialectName() {
		return "PostgreSQL";
	}
}
