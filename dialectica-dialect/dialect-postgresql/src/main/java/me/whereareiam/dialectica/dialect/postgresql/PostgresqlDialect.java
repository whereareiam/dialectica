package me.whereareiam.dialectica.dialect.postgresql;

import me.whereareiam.dialectica.common.AnsiDialect;
import me.whereareiam.dialectica.dialect.SchemaRenderer;
import me.whereareiam.dialectica.dialect.StatementRenderer;
import org.jetbrains.annotations.NotNull;

import java.sql.DatabaseMetaData;
import java.sql.SQLException;
import java.util.List;

/**
 * The dialect of PostgreSQL.
 */
public final class PostgresqlDialect extends AnsiDialect {
	private final SchemaRenderer schemaRenderer = new PostgresqlSchemaRenderer(this);
	private final StatementRenderer statementRenderer = new PostgresqlStatementRenderer(this);

	@Override
	public @NotNull String name() {
		return "PostgreSQL";
	}

	@Override
	public boolean accepts(@NotNull DatabaseMetaData metaData) throws SQLException {
		return "PostgreSQL".equalsIgnoreCase(metaData.getDatabaseProductName());
	}

	@Override
	public @NotNull SchemaRenderer schemaRenderer() {
		return schemaRenderer;
	}

	@Override
	public @NotNull StatementRenderer statementRenderer() {
		return statementRenderer;
	}

	// The script is UTF-8, and its strings double a quote and keep a backslash as it is.
	@Override
	public @NotNull List<String> scriptSession() {
		return List.of("SET client_encoding = 'UTF8'", "SET standard_conforming_strings = on");
	}
}
