package com.desg.sqlengine.schema;

import com.fasterxml.jackson.databind.JsonNode;
import org.apache.calcite.rel.type.RelDataType;
import org.apache.calcite.rel.type.RelDataTypeFactory;
import org.apache.calcite.schema.impl.AbstractTable;
import org.apache.calcite.sql.type.SqlTypeName;

import java.util.ArrayList;
import java.util.List;

public class SimpleTable extends AbstractTable {

    private final List<ColumnDef> columns;

    public SimpleTable(List<ColumnDef> columns) {
        this.columns = columns;
    }

    public static SimpleTable fromJson(JsonNode columnsNode) {
        List<ColumnDef> columns = new ArrayList<>();
        for (JsonNode col : columnsNode) {
            String name = col.get("name").asText();
            String type = col.get("type").asText();
            int precision = col.has("precision") ? col.get("precision").asInt(-1) : -1;
            int scale = col.has("scale") ? col.get("scale").asInt(-1) : -1;
            boolean nullable = !col.has("nullable") || col.get("nullable").asBoolean(true);
            columns.add(new ColumnDef(name, type, precision, scale, nullable));
        }
        return new SimpleTable(columns);
    }

    @Override
    public RelDataType getRowType(RelDataTypeFactory typeFactory) {
        RelDataTypeFactory.Builder builder = typeFactory.builder();
        for (ColumnDef col : columns) {
            SqlTypeName typeName = mapType(col.type);
            RelDataType relType;
            if (col.precision > 0 && col.scale > 0) {
                relType = typeFactory.createSqlType(typeName, col.precision, col.scale);
            } else if (col.precision > 0) {
                relType = typeFactory.createSqlType(typeName, col.precision);
            } else {
                relType = typeFactory.createSqlType(typeName);
            }
            if (col.nullable) {
                relType = typeFactory.createTypeWithNullability(relType, true);
            }
            builder.add(col.name, relType);
        }
        return builder.build();
    }

    private static SqlTypeName mapType(String type) {
        switch (type.toUpperCase()) {
            case "INTEGER":
            case "INT": return SqlTypeName.INTEGER;
            case "BIGINT":
            case "LONG": return SqlTypeName.BIGINT;
            case "SMALLINT": return SqlTypeName.SMALLINT;
            case "TINYINT": return SqlTypeName.TINYINT;
            case "VARCHAR":
            case "TEXT":
            case "STRING": return SqlTypeName.VARCHAR;
            case "CHAR": return SqlTypeName.CHAR;
            case "DECIMAL":
            case "NUMERIC": return SqlTypeName.DECIMAL;
            case "FLOAT":
            case "REAL": return SqlTypeName.FLOAT;
            case "DOUBLE": return SqlTypeName.DOUBLE;
            case "BOOLEAN":
            case "BOOL": return SqlTypeName.BOOLEAN;
            case "DATE": return SqlTypeName.DATE;
            case "TIME": return SqlTypeName.TIME;
            case "TIMESTAMP":
            case "DATETIME": return SqlTypeName.TIMESTAMP;
            default: return SqlTypeName.VARCHAR;
        }
    }

    private static class ColumnDef {
        final String name;
        final String type;
        final int precision;
        final int scale;
        final boolean nullable;

        ColumnDef(String name, String type, int precision, int scale, boolean nullable) {
            this.name = name;
            this.type = type;
            this.precision = precision;
            this.scale = scale;
            this.nullable = nullable;
        }
    }
}
