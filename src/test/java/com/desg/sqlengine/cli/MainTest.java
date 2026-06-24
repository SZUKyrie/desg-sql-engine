package com.desg.sqlengine.cli;

import com.desg.sqlengine.Main;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.jupiter.api.Assertions.*;

class MainTest {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private String captureStdout(Runnable action) {
        PrintStream originalOut = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        System.setOut(new PrintStream(baos));
        try {
            action.run();
        } catch (Exception e) {
            // Main calls System.exit, ignore in tests
        } finally {
            System.setOut(originalOut);
        }
        return baos.toString().trim();
    }

    @Test
    void testMetaCommand() throws Exception {
        String output = captureStdout(() -> {
            try {
                String result = com.desg.sqlengine.cli.CommandRouter.route(new String[]{"meta"});
                System.out.println(result);
            } catch (Exception e) {
                fail(e);
            }
        });
        JsonNode json = MAPPER.readTree(output);
        assertEquals("desg-sql-engine", json.get("name").asText());
        assertEquals("1.0.0", json.get("version").asText());
        assertTrue(json.get("supportedDialects").isArray());
    }

    @Test
    void testRewriteCommand() throws Exception {
        String output = captureStdout(() -> {
            try {
                String result = CommandRouter.route(new String[]{
                        "rewrite", "--source", "mysql", "--target", "postgresql",
                        "--sql", "SELECT `id` FROM `users`"
                });
                System.out.println(result);
            } catch (Exception e) {
                fail(e);
            }
        });
        JsonNode json = MAPPER.readTree(output);
        assertEquals("success", json.get("status").asText());
        assertNotNull(json.get("rewrittenSql").asText());
    }

    @Test
    void testRewriteMissingArgs() throws Exception {
        String output = captureStdout(() -> {
            try {
                String result = CommandRouter.route(new String[]{"rewrite", "--source", "mysql"});
                System.out.println(result);
            } catch (Exception e) {
                fail(e);
            }
        });
        JsonNode json = MAPPER.readTree(output);
        assertTrue(json.has("error"));
    }

    @Test
    void testValidateCommand() throws Exception {
        String output = captureStdout(() -> {
            try {
                String result = CommandRouter.route(new String[]{
                        "validate", "--dialect", "mysql", "--sql", "SELECT 1 FROM t"
                });
                System.out.println(result);
            } catch (Exception e) {
                fail(e);
            }
        });
        JsonNode json = MAPPER.readTree(output);
        assertEquals("success", json.get("status").asText());
        assertTrue(json.get("valid").asBoolean());
    }

    @Test
    void testUnknownCommand() throws Exception {
        String output = captureStdout(() -> {
            try {
                String result = CommandRouter.route(new String[]{"foobar"});
                System.out.println(result);
            } catch (Exception e) {
                fail(e);
            }
        });
        JsonNode json = MAPPER.readTree(output);
        assertTrue(json.has("error"));
        assertTrue(json.get("error").asText().contains("Unknown command"));
    }
}
