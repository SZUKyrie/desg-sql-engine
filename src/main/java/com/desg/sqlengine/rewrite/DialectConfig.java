package com.desg.sqlengine.rewrite;

import org.apache.calcite.config.Lex;
import org.apache.calcite.sql.SqlDialect;
import org.apache.calcite.sql.dialect.MysqlSqlDialect;
import org.apache.calcite.sql.dialect.OracleSqlDialect;
import org.apache.calcite.sql.dialect.PostgresqlSqlDialect;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class DialectConfig {

    private static final Map<String, SqlDialect> DIALECTS = new HashMap<>();
    private static final Map<String, Lex> LEX_MAP = new HashMap<>();

    static {
        DIALECTS.put("mysql", MysqlSqlDialect.DEFAULT);
        DIALECTS.put("postgresql", PostgresqlSqlDialect.DEFAULT);
        DIALECTS.put("pg", PostgresqlSqlDialect.DEFAULT);
        DIALECTS.put("oracle", OracleSqlDialect.DEFAULT);

        LEX_MAP.put("mysql", Lex.MYSQL);
        LEX_MAP.put("postgresql", Lex.MYSQL_ANSI);
        LEX_MAP.put("pg", Lex.MYSQL_ANSI);
        LEX_MAP.put("oracle", Lex.ORACLE);
    }

    public static SqlDialect getDialect(String name) {
        SqlDialect dialect = DIALECTS.get(name.toLowerCase());
        if (dialect == null) {
            throw new IllegalArgumentException("Unsupported dialect: " + name
                    + ". Supported: mysql, postgresql, oracle");
        }
        return dialect;
    }

    public static Lex getLex(String name) {
        Lex lex = LEX_MAP.get(name.toLowerCase());
        if (lex == null) {
            return Lex.JAVA;
        }
        return lex;
    }

    public static boolean isSupported(String name) {
        return DIALECTS.containsKey(name.toLowerCase());
    }

    public static Set<String> supportedDialects() {
        return Set.of("mysql", "postgresql", "oracle");
    }
}
