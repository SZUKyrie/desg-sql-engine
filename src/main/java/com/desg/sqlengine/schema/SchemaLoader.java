package com.desg.sqlengine.schema;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.calcite.jdbc.CalciteSchema;
import org.apache.calcite.schema.SchemaPlus;
import org.apache.calcite.schema.impl.AbstractSchema;
import org.apache.calcite.tools.Frameworks;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class SchemaLoader {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    public static SchemaPlus loadFromFile(String path) throws IOException {
        JsonNode root = MAPPER.readTree(new File(path));
        return buildSchema(root);
    }

    public static SchemaPlus loadFromString(String json) throws IOException {
        JsonNode root = MAPPER.readTree(json);
        return buildSchema(root);
    }

    private static SchemaPlus buildSchema(JsonNode root) {
        SchemaPlus rootSchema = Frameworks.createRootSchema(true);

        JsonNode tables = root.get("tables");
        if (tables == null || !tables.isArray()) {
            return rootSchema;
        }

        Map<String, SimpleTable> tableMap = new HashMap<>();
        for (JsonNode tableNode : tables) {
            String tableName = tableNode.get("name").asText();
            JsonNode columns = tableNode.get("columns");
            if (columns != null && columns.isArray()) {
                SimpleTable table = SimpleTable.fromJson(columns);
                tableMap.put(tableName, table);
            }
        }

        String schemaName = root.has("schemaName") ? root.get("schemaName").asText() : "default";
        SchemaPlus schema = rootSchema.add(schemaName, new AbstractSchema() {});
        for (Map.Entry<String, SimpleTable> entry : tableMap.entrySet()) {
            schema.add(entry.getKey(), entry.getValue());
        }

        return rootSchema;
    }
}
