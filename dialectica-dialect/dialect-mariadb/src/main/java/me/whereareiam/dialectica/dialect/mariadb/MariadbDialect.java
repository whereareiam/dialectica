package me.whereareiam.dialectica.dialect.mariadb;

import me.whereareiam.dialectica.dialect.SchemaRenderer;
import me.whereareiam.dialectica.dialect.StatementRenderer;
import me.whereareiam.dialectica.dialect.mysql.MysqlDialect;
import org.jetbrains.annotations.NotNull;

import java.sql.DatabaseMetaData;
import java.sql.SQLException;

/**
 * The dialect of MariaDB, reached through MariaDB's driver or MySQL's, which calls the server MySQL
 * and only names MariaDB in its version. It is MySQL's dialect except for a
 * literal default of unlimited text, the name of a collation and the way an upsert reads the inserted values.
 */
public final class MariadbDialect extends MysqlDialect {
	private final SchemaRenderer schemaRenderer = new MariadbSchemaRenderer(this);
	private final StatementRenderer statementRenderer = new MariadbStatementRenderer(this);

	@Override
	public @NotNull String name() {
		return "MariaDB";
	}

	@Override
	public boolean accepts(@NotNull DatabaseMetaData metaData) throws SQLException {
		String product = metaData.getDatabaseProductName();
		if ("MariaDB".equalsIgnoreCase(product)) return true;

		return "MySQL".equalsIgnoreCase(product) && metaData.getDatabaseProductVersion().contains("MariaDB");
	}

	@Override
	public @NotNull SchemaRenderer schemaRenderer() {
		return schemaRenderer;
	}

	@Override
	public @NotNull StatementRenderer statementRenderer() {
		return statementRenderer;
	}
}
