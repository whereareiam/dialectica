package me.whereareiam.dialectica;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Runs the {@link ScriptRendererContract} on H2 in memory.
 */
class ScriptRendererH2Test extends ScriptRendererContract {
	@Override
	protected Connection open() throws SQLException {
		return DriverManager.getConnection("jdbc:h2:mem:");
	}

	@Override
	protected String dialectName() {
		return "H2";
	}
}
