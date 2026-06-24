package com.desg.sqlengine.rewrite;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PostgresToMysqlTest {

    private SqlRewriter rewriter;

    @BeforeEach
    void setUp() {
        rewriter = new SqlRewriter();
    }

    @Test
    void testSimpleSelect() {
        RewriteResult result = rewriter.rewrite(
                "SELECT \"id\", \"name\" FROM \"users\"",
                "postgresql", "mysql");
        assertTrue(result.isSuccess(), result.getErrorMessage());
        assertNotNull(result.getRewrittenSql());
    }

    @Test
    void testSelectWithLimit() {
        RewriteResult result = rewriter.rewrite(
                "SELECT * FROM \"orders\" LIMIT 10",
                "postgresql", "mysql");
        assertTrue(result.isSuccess(), result.getErrorMessage());
        assertTrue(result.getRewrittenSql().toUpperCase().contains("LIMIT"));
    }

    @Test
    void testSelectWithLimitOffset() {
        RewriteResult result = rewriter.rewrite(
                "SELECT * FROM \"orders\" LIMIT 10 OFFSET 20",
                "postgresql", "mysql");
        assertTrue(result.isSuccess(), result.getErrorMessage());
        String upper = result.getRewrittenSql().toUpperCase();
        assertTrue(upper.contains("LIMIT"));
    }

    @Test
    void testCast() {
        RewriteResult result = rewriter.rewrite(
                "SELECT CAST(\"amount\" AS INTEGER) FROM \"orders\"",
                "postgresql", "mysql");
        assertTrue(result.isSuccess(), result.getErrorMessage());
        assertTrue(result.getRewrittenSql().toUpperCase().contains("CAST"));
    }

    @Test
    void testCoalesce() {
        RewriteResult result = rewriter.rewrite(
                "SELECT COALESCE(\"name\", 'unknown') FROM \"users\"",
                "postgresql", "mysql");
        assertTrue(result.isSuccess(), result.getErrorMessage());
        assertNotNull(result.getRewrittenSql());
    }

    @Test
    void testLeftJoin() {
        RewriteResult result = rewriter.rewrite(
                "SELECT \"u\".\"id\", \"o\".\"total\" FROM \"users\" \"u\" "
                        + "LEFT JOIN \"orders\" \"o\" ON \"u\".\"id\" = \"o\".\"user_id\"",
                "postgresql", "mysql");
        assertTrue(result.isSuccess(), result.getErrorMessage());
        assertTrue(result.getRewrittenSql().toUpperCase().contains("LEFT JOIN"));
    }

    @Test
    void testUnion() {
        RewriteResult result = rewriter.rewrite(
                "SELECT \"id\" FROM \"users\" UNION ALL SELECT \"id\" FROM \"admins\"",
                "postgresql", "mysql");
        assertTrue(result.isSuccess(), result.getErrorMessage());
        assertTrue(result.getRewrittenSql().toUpperCase().contains("UNION ALL"));
    }

    @Test
    void testExists() {
        RewriteResult result = rewriter.rewrite(
                "SELECT * FROM \"users\" WHERE EXISTS (SELECT 1 FROM \"orders\" WHERE \"orders\".\"user_id\" = \"users\".\"id\")",
                "postgresql", "mysql");
        assertTrue(result.isSuccess(), result.getErrorMessage());
        assertTrue(result.getRewrittenSql().toUpperCase().contains("EXISTS"));
    }
}
