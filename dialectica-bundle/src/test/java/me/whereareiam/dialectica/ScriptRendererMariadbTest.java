package me.whereareiam.dialectica;

import org.junit.jupiter.api.Tag;
import org.testcontainers.containers.MariaDBContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Runs the {@link ScriptRendererContract} on MariaDB in a container.
 */
@Tag("database-container")
@Testcontainers
class ScriptRendererMariadbTest extends ScriptRendererContract {
	@Container
	private static final MariaDBContainer<?> DATABASE = new MariaDBContainer<>("mariadb:12");

	@Override
	protected Connection open() throws SQLException {
		return DriverManager.getConnection(DATABASE.getJdbcUrl(), DATABASE.getUsername(), DATABASE.getPassword());
	}

	@Override
	protected String dialectName() {
		return "MariaDB";
	}
}
