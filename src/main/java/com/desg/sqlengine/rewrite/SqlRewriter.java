package com.desg.sqlengine.rewrite;

import org.apache.calcite.config.Lex;
import org.apache.calcite.sql.SqlDialect;
import org.apache.calcite.sql.SqlNode;
import org.apache.calcite.sql.parser.SqlParseException;
import org.apache.calcite.sql.parser.SqlParser;
import org.apache.calcite.sql.parser.babel.SqlBabelParserImpl;
import org.apache.calcite.sql.validate.SqlConformanceEnum;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

public class SqlRewriter {

    private static final Logger LOG = LoggerFactory.getLogger(SqlRewriter.class);

    public RewriteResult rewrite(String sql, String sourceDialect, String targetDialect) {
        if (!DialectConfig.isSupported(sourceDialect)) {
            return RewriteResult.failure(sourceDialect, targetDialect, sql,
                    "Unsupported source dialect: " + sourceDialect);
        }
        if (!DialectConfig.isSupported(targetDialect)) {
            return RewriteResult.failure(sourceDialect, targetDialect, sql,
                    "Unsupported target dialect: " + targetDialect);
        }

        List<String> warnings = new ArrayList<>();

        // Phase 1: Parse (try Babel first, fall back to standard parser)
        long parseStart = System.currentTimeMillis();
        SqlNode sqlNode;
        try {
            sqlNode = parseWithFallback(sql, sourceDialect);
        } catch (SqlParseException e) {
            return RewriteResult.failure(sourceDialect, targetDialect, sql,
                    "Parse error: " + e.getMessage());
        }
        long parseTimeMs = System.currentTimeMillis() - parseStart;

        // Phase 2: Unparse to target dialect
        long rewriteStart = System.currentTimeMillis();
        SqlDialect target = DialectConfig.getDialect(targetDialect);
        String rewrittenSql;
        try {
            rewrittenSql = sqlNode.toSqlString(c -> c.withDialect(target)
                    .withAlwaysUseParentheses(false)
                    .withSelectListItemsOnSeparateLines(false)
                    .withIndentation(0)).getSql();
        } catch (Exception e) {
            return RewriteResult.failure(sourceDialect, targetDialect, sql,
                    "Rewrite error: " + e.getMessage());
        }
        long rewriteTimeMs = System.currentTimeMillis() - rewriteStart;

        if (sourceDialect.equalsIgnoreCase(targetDialect)) {
            warnings.add("Source and target dialect are the same");
        }

        return RewriteResult.success(sourceDialect, targetDialect, sql,
                rewrittenSql, warnings, parseTimeMs, rewriteTimeMs);
    }

    public boolean validate(String sql, String dialect) {
        try {
            parseWithFallback(sql, dialect);
            return true;
        } catch (SqlParseException e) {
            LOG.debug("Validation failed for dialect={}: {}", dialect, e.getMessage());
            return false;
        }
    }

    private SqlNode parseWithFallback(String sql, String dialect) throws SqlParseException {
        // Try Babel parser first (handles multi-dialect SELECT syntax, :: casts, backticks)
        try {
            SqlParser.Config babelConfig = SqlParser.config()
                    .withParserFactory(SqlBabelParserImpl.FACTORY)
                    .withLex(DialectConfig.getLex(dialect))
                    .withConformance(SqlConformanceEnum.BABEL)
                    .withCaseSensitive(false)
                    .withIdentifierMaxLength(256);
            return SqlParser.create(sql, babelConfig).parseStmt();
        } catch (SqlParseException e1) {
            LOG.debug("Babel parse failed, trying standard parser: {}", e1.getMessage());
        }

        // Fallback: standard parser with same lex
        try {
            SqlParser.Config standardConfig = SqlParser.config()
                    .withLex(DialectConfig.getLex(dialect))
                    .withConformance(SqlConformanceEnum.LENIENT)
                    .withCaseSensitive(false)
                    .withIdentifierMaxLength(256);
            return SqlParser.create(sql, standardConfig).parseStmt();
        } catch (SqlParseException e2) {
            LOG.debug("Standard parse also failed, trying MYSQL_ANSI: {}", e2.getMessage());
        }

        // Final fallback: MYSQL_ANSI lex (double-quote identifiers, handles UPDATE SET)
        SqlParser.Config ansiConfig = SqlParser.config()
                .withLex(Lex.MYSQL_ANSI)
                .withConformance(SqlConformanceEnum.LENIENT)
                .withCaseSensitive(false)
                .withIdentifierMaxLength(256);
        return SqlParser.create(sql, ansiConfig).parseStmt();
    }

    private SqlParser.Config createParserConfig(String dialect) {
        return SqlParser.config()
                .withParserFactory(SqlBabelParserImpl.FACTORY)
                .withLex(DialectConfig.getLex(dialect))
                .withConformance(SqlConformanceEnum.LENIENT)
                .withCaseSensitive(false)
                .withIdentifierMaxLength(256);
    }
}
