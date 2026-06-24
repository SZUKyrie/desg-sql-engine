package com.desg.sqlengine.rewrite;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class OracleToPostgresTest {

    private SqlRewriter rewriter;

    @BeforeEach
    void setUp() {
        rewriter = new SqlRewriter();
    }

    @Test
    void testSimpleSelect() {
        RewriteResult result = rewriter.rewrite(
                "SELECT \"id\", \"name\" FROM \"users\"",
                "oracle", "postgresql");
        assertTrue(result.isSuccess(), result.getErrorMessage());
        assertNotNull(result.getRewrittenSql());
    }

    @Test
    void testSelectFromDual() {
        RewriteResult result = rewriter.rewrite(
                "SELECT 1 FROM DUAL",
                "oracle", "postgresql");
        assertTrue(result.isSuccess(), result.getErrorMessage());
        assertNotNull(result.getRewrittenSql());
    }

    @Test
    void testCaseWhen() {
        RewriteResult result = rewriter.rewrite(
                "SELECT CASE WHEN \"status\" = 1 THEN 'active' ELSE 'inactive' END AS \"label\" FROM \"users\"",
                "oracle", "postgresql");
        assertTrue(result.isSuccess(), result.getErrorMessage());
        assertTrue(result.getRewrittenSql().toUpperCase().contains("CASE"));
    }

    @Test
    void testAggregation() {
        RewriteResult result = rewriter.rewrite(
                "SELECT \"dept\", COUNT(*), AVG(\"salary\") FROM \"employees\" GROUP BY \"dept\"",
                "oracle", "postgresql");
        assertTrue(result.isSuccess(), result.getErrorMessage());
        String upper = result.getRewrittenSql().toUpperCase();
        assertTrue(upper.contains("COUNT"));
        assertTrue(upper.contains("AVG"));
    }

    @Test
    void testSubqueryInFrom() {
        RewriteResult result = rewriter.rewrite(
                "SELECT \"t\".\"id\" FROM (SELECT \"id\", \"name\" FROM \"users\" WHERE \"active\" = 1) \"t\"",
                "oracle", "postgresql");
        assertTrue(result.isSuccess(), result.getErrorMessage());
        assertNotNull(result.getRewrittenSql());
    }

    @Test
    void testInsertSelect() {
        RewriteResult result = rewriter.rewrite(
                "INSERT INTO \"archive\" (\"id\", \"name\") SELECT \"id\", \"name\" FROM \"users\" WHERE \"created_at\" < '2024-01-01'",
                "oracle", "postgresql");
        assertTrue(result.isSuccess(), result.getErrorMessage());
        assertTrue(result.getRewrittenSql().toUpperCase().contains("INSERT INTO"));
    }
}
