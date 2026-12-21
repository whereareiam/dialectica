package me.whereareiam.dialectica;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import me.whereareiam.dialectica.schema.ForeignKeyDefinition;
import me.whereareiam.dialectica.schema.Schema;
import me.whereareiam.dialectica.schema.TableDefinition;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Orders the tables of a schema so that a table comes after the tables of the same schema it
 * references, the order in which they can be created.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
final class SchemaOrder {
	static List<TableDefinition> of(Schema schema) {
		Map<String, TableDefinition> pending = new LinkedHashMap<>();
		for (TableDefinition table : schema.getTables())
			pending.put(table.getName(), table);

		List<TableDefinition> ordered = new ArrayList<>();
		while (!pending.isEmpty()) {
			TableDefinition next = pending.values().stream()
					.filter(table -> !referencesPending(table, pending))
					.findFirst()
					.orElseThrow(() -> new IllegalArgumentException("Tables " + pending.keySet() + " reference each other in a cycle"));

			ordered.add(next);
			pending.remove(next.getName());
		}

		return ordered;
	}

	private static boolean referencesPending(TableDefinition table, Map<String, TableDefinition> pending) {
		for (ForeignKeyDefinition foreignKey : table.getForeignKeys()) {
			String referenced = foreignKey.getReferencedTable();
			if (!referenced.equals(table.getName()) && pending.containsKey(referenced)) return true;
		}

		return false;
	}
}
