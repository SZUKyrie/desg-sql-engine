# DESG SQL Engine

SQL dialect rewriting engine for the [DESG Database Simulation Visualization Platform](https://github.com/SZUKyrie/desg-db-simulation-viz). Translates SQL between MySQL, PostgreSQL, and Oracle dialects.

## Architecture

```
Input SQL (source dialect) → Calcite Babel Parser → SqlNode AST → SqlDialect Unparser → Output SQL (target dialect)
```

- **Parser**: Apache Calcite Babel (multi-dialect SQL parser)
- **Dialect handling**: Calcite SqlDialect (MysqlSqlDialect, PostgresqlSqlDialect, OracleSqlDialect)
- **Fallback**: Standard Calcite parser for DML edge cases

## Quick Start

```bash
# Build
mvn clean package

# Test
java -jar target/desg-sql-engine-1.0.0.jar meta

# Rewrite MySQL → PostgreSQL
java -jar target/desg-sql-engine-1.0.0.jar rewrite \
  --source mysql --target postgresql \
  --sql "SELECT \`id\`, \`name\` FROM \`users\` WHERE \`age\` > 18 LIMIT 10"
```

## CLI Commands

| Command | Description |
|---------|-------------|
| `meta` | Engine metadata (version, supported dialects) |
| `rewrite --source <d> --target <d> --sql <sql>` | Rewrite single SQL statement |
| `batch --source <d> --target <d> --file <path>` | Batch rewrite from file |
| `validate --dialect <d> --sql <sql>` | Validate SQL syntax |

Supported dialects: `mysql`, `postgresql`, `oracle`

## Output Format

All commands output JSON to stdout:

```json
{
  "status": "success",
  "sourceDialect": "mysql",
  "targetDialect": "postgresql",
  "originalSql": "SELECT `id` FROM `users` LIMIT 10",
  "rewrittenSql": "SELECT \"id\"\nFROM \"users\"\nFETCH NEXT 10 ROWS ONLY",
  "warnings": [],
  "parseTimeMs": 98,
  "rewriteTimeMs": 8
}
```

## Integration with DESG Platform

Copy the built JAR to the DESG platform's `jars/` directory:

```bash
cp target/desg-sql-engine-1.0.0.jar /path/to/desg-db-simulation-viz/jars/
```

The DESG platform invokes it via `subprocess`:
```
java -jar jars/desg-sql-engine.jar rewrite --source mysql --target postgresql --sql "..."
```

## Known Limitations

- **UPDATE statements**: Calcite's parser has a `SET` keyword ambiguity with UPDATE; workaround requires double-quoted identifiers. Phase 2 will integrate ShardingSphere's ANTLR4 parser for full MySQL UPDATE support.
- **Oracle CONNECT BY**: Not supported (no RelNode equivalent)
- **DDL**: CREATE TABLE dialect conversion not yet implemented

## Dependencies

- Apache Calcite 1.37.0 (core + babel)
- Jackson 2.16.1 (JSON I/O)
- Java 11+

## License

MIT
