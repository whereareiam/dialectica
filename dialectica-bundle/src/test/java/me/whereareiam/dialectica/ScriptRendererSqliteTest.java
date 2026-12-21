package me.whereareiam.dialectica;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Runs the {@link ScriptRendererContract} on SQLite in memory.
 */
class ScriptRendererSqliteTest extends ScriptRendererContract {
	@Override
	protected Connection open() throws SQLException {
		return DriverManager.getConnection("jdbc:sqlite::memory:");
	}

	@Override
	protected String dialectName() {
		return "SQLite";
	}
}
