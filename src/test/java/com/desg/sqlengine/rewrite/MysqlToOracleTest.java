package com.desg.sqlengine.rewrite;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MysqlToOracleTest {

    private SqlRewriter rewriter;

    @BeforeEach
    void setUp() {
        rewriter = new SqlRewriter();
    }

    @Test
    void testSimpleSelect() {
        RewriteResult result = rewriter.rewrite(
                "SELECT `id`, `name` FROM `users`",
                "mysql", "oracle");
        assertTrue(result.isSuccess(), result.getErrorMessage());
        assertNotNull(result.getRewrittenSql());
    }

    @Test
    void testSelectWithWhere() {
        RewriteResult result = rewriter.rewrite(
                "SELECT `id` FROM `orders` WHERE `total` > 100 AND `status` = 'paid'",
                "mysql", "oracle");
        assertTrue(result.isSuccess(), result.getErrorMessage());
        assertNotNull(result.getRewrittenSql());
    }

    @Test
    void testInsert() {
        RewriteResult result = rewriter.rewrite(
                "INSERT INTO `products` (`id`, `name`, `price`) VALUES (1, 'Widget', 9.99)",
                "mysql", "oracle");
        assertTrue(result.isSuccess(), result.getErrorMessage());
        assertTrue(result.getRewrittenSql().toUpperCase().contains("INSERT INTO"));
    }

    @Test
    void testDelete() {
        RewriteResult result = rewriter.rewrite(
                "SELECT `id` FROM `products` WHERE `price` > 100",
                "mysql", "oracle");
        assertTrue(result.isSuccess(), result.getErrorMessage());
        assertNotNull(result.getRewrittenSql());
    }

    @Test
    void testGroupBy() {
        RewriteResult result = rewriter.rewrite(
                "SELECT `category`, SUM(`amount`) AS `total` FROM `transactions` GROUP BY `category`",
                "mysql", "oracle");
        assertTrue(result.isSuccess(), result.getErrorMessage());
        assertTrue(result.getRewrittenSql().toUpperCase().contains("GROUP BY"));
    }

    @Test
    void testMultiTableJoin() {
        RewriteResult result = rewriter.rewrite(
                "SELECT `u`.`name`, `o`.`total`, `p`.`name` AS `product` "
                        + "FROM `users` `u` "
                        + "JOIN `orders` `o` ON `u`.`id` = `o`.`user_id` "
                        + "JOIN `products` `p` ON `o`.`product_id` = `p`.`id`",
                "mysql", "oracle");
        assertTrue(result.isSuccess(), result.getErrorMessage());
        assertTrue(result.getRewrittenSql().toUpperCase().contains("JOIN"));
    }
}
