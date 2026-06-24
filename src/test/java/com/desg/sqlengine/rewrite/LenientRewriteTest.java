package com.desg.sqlengine.rewrite;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LenientRewriteTest {

    private SqlRewriter rewriter;

    @BeforeEach
    void setUp() {
        rewriter = new SqlRewriter();
    }

    @Test
    void testInvalidSqlReturnsError() {
        RewriteResult result = rewriter.rewrite(
                "SELEC * FORM users", "mysql", "postgresql");
        assertFalse(result.isSuccess());
        assertNotNull(result.getErrorMessage());
        assertTrue(result.getErrorMessage().contains("Parse error"));
    }

    @Test
    void testUnsupportedSourceDialect() {
        RewriteResult result = rewriter.rewrite(
                "SELECT 1", "sqlite", "mysql");
        assertFalse(result.isSuccess());
        assertTrue(result.getErrorMessage().contains("Unsupported source dialect"));
    }

    @Test
    void testUnsupportedTargetDialect() {
        RewriteResult result = rewriter.rewrite(
                "SELECT 1", "mysql", "sqlite");
        assertFalse(result.isSuccess());
        assertTrue(result.getErrorMessage().contains("Unsupported target dialect"));
    }

    @Test
    void testSameDialectWarning() {
        RewriteResult result = rewriter.rewrite(
                "SELECT 1 FROM t", "mysql", "mysql");
        assertTrue(result.isSuccess());
        assertTrue(result.getWarnings().stream()
                .anyMatch(w -> w.contains("same")));
    }

    @Test
    void testValidate() {
        assertTrue(rewriter.validate("SELECT 1 FROM t", "mysql"));
        assertTrue(rewriter.validate("SELECT * FROM \"users\"", "postgresql"));
        assertFalse(rewriter.validate("SELEC * FORM", "mysql"));
    }

    @Test
    void testComplexNestedQuery() {
        String sql = "SELECT `a`.`id`, "
                + "(SELECT COUNT(*) FROM `orders` `o` WHERE `o`.`user_id` = `a`.`id`) AS `order_count` "
                + "FROM `users` `a` "
                + "WHERE `a`.`status` = 'active' "
                + "ORDER BY `order_count` DESC "
                + "LIMIT 20";
        RewriteResult result = rewriter.rewrite(sql, "mysql", "postgresql");
        assertTrue(result.isSuccess(), result.getErrorMessage());
        assertNotNull(result.getRewrittenSql());
    }

    @Test
    void testAllPairsWork() {
        String[] dialects = {"mysql", "postgresql", "oracle"};
        String sql = "SELECT 1";
        for (String source : dialects) {
            for (String target : dialects) {
                RewriteResult result = rewriter.rewrite(sql, source, target);
                assertTrue(result.isSuccess(),
                        String.format("%s→%s failed: %s", source, target, result.getErrorMessage()));
            }
        }
    }
}
