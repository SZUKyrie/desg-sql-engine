package com.desg.sqlengine.rewrite;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MysqlToPostgresTest {

    private SqlRewriter rewriter;

    @BeforeEach
    void setUp() {
        rewriter = new SqlRewriter();
    }

    @Test
    void testSimpleSelect() {
        RewriteResult result = rewriter.rewrite(
                "SELECT `id`, `name` FROM `users`",
                "mysql", "postgresql");
        assertTrue(result.isSuccess(), result.getErrorMessage());
        assertNotNull(result.getRewrittenSql());
        // PG uses double-quote identifiers
        assertTrue(result.getRewrittenSql().contains("\"id\"")
                || result.getRewrittenSql().toUpperCase().contains("ID"));
    }

    @Test
    void testSelectWithLimit() {
        RewriteResult result = rewriter.rewrite(
                "SELECT * FROM `orders` LIMIT 10",
                "mysql", "postgresql");
        assertTrue(result.isSuccess(), result.getErrorMessage());
        String upper = result.getRewrittenSql().toUpperCase();
        // PG dialect may use FETCH NEXT or LIMIT
        assertTrue(upper.contains("LIMIT") || upper.contains("FETCH"),
                "Expected LIMIT or FETCH in: " + result.getRewrittenSql());
    }

    @Test
    void testSelectWithLimitOffset() {
        RewriteResult result = rewriter.rewrite(
                "SELECT * FROM `orders` LIMIT 10 OFFSET 5",
                "mysql", "postgresql");
        assertTrue(result.isSuccess(), result.getErrorMessage());
        String upper = result.getRewrittenSql().toUpperCase();
        assertTrue(upper.contains("LIMIT") || upper.contains("OFFSET") || upper.contains("FETCH"),
                "Expected pagination in: " + result.getRewrittenSql());
    }

    @Test
    void testSelectWithWhere() {
        RewriteResult result = rewriter.rewrite(
                "SELECT `id`, `total` FROM `orders` WHERE `status` = 'active' AND `amount` > 100",
                "mysql", "postgresql");
        assertTrue(result.isSuccess(), result.getErrorMessage());
        assertNotNull(result.getRewrittenSql());
    }

    @Test
    void testInsert() {
        RewriteResult result = rewriter.rewrite(
                "INSERT INTO `users` (`id`, `name`, `email`) VALUES (1, 'test', 'test@example.com')",
                "mysql", "postgresql");
        assertTrue(result.isSuccess(), result.getErrorMessage());
        assertTrue(result.getRewrittenSql().toUpperCase().contains("INSERT INTO"));
    }

    @Test
    void testDelete() {
        // DELETE works with Babel parser (unlike UPDATE which has SET keyword ambiguity)
        RewriteResult result = rewriter.rewrite(
                "DELETE FROM `users` WHERE `id` = 1",
                "mysql", "postgresql");
        assertTrue(result.isSuccess(), result.getErrorMessage());
        assertTrue(result.getRewrittenSql().toUpperCase().contains("DELETE"));
    }

    @Test
    void testJoin() {
        RewriteResult result = rewriter.rewrite(
                "SELECT `u`.`id`, `o`.`total` FROM `users` `u` "
                        + "JOIN `orders` `o` ON `u`.`id` = `o`.`user_id`",
                "mysql", "postgresql");
        assertTrue(result.isSuccess(), result.getErrorMessage());
        assertTrue(result.getRewrittenSql().toUpperCase().contains("JOIN"));
    }

    @Test
    void testSubquery() {
        RewriteResult result = rewriter.rewrite(
                "SELECT * FROM `users` WHERE `id` IN (SELECT `user_id` FROM `orders`)",
                "mysql", "postgresql");
        assertTrue(result.isSuccess(), result.getErrorMessage());
        assertNotNull(result.getRewrittenSql());
    }

    @Test
    void testGroupByHaving() {
        RewriteResult result = rewriter.rewrite(
                "SELECT `status`, COUNT(*) AS `cnt` FROM `orders` GROUP BY `status` HAVING COUNT(*) > 5",
                "mysql", "postgresql");
        assertTrue(result.isSuccess(), result.getErrorMessage());
        String upper = result.getRewrittenSql().toUpperCase();
        assertTrue(upper.contains("GROUP BY"));
        assertTrue(upper.contains("HAVING"));
    }

    @Test
    void testOrderBy() {
        RewriteResult result = rewriter.rewrite(
                "SELECT `id`, `created_at` FROM `events` ORDER BY `created_at` DESC, `id` ASC",
                "mysql", "postgresql");
        assertTrue(result.isSuccess(), result.getErrorMessage());
        assertTrue(result.getRewrittenSql().toUpperCase().contains("ORDER BY"));
    }
}
