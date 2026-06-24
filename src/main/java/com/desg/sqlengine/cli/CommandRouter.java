package com.desg.sqlengine.cli;

import com.desg.sqlengine.rewrite.RewriteResult;
import com.desg.sqlengine.rewrite.SqlRewriter;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class CommandRouter {

    public static String route(String[] args) throws Exception {
        String command = args[0];
        switch (command) {
            case "meta":
                return handleMeta();
            case "rewrite":
                return handleRewrite(args);
            case "batch":
                return handleBatch(args);
            case "validate":
                return handleValidate(args);
            default:
                return JsonOutput.error("Unknown command: " + command + ". Use: rewrite|batch|validate|meta");
        }
    }

    private static String handleMeta() {
        return JsonOutput.meta();
    }

    private static String handleRewrite(String[] args) {
        String source = null, target = null, sql = null;

        for (int i = 1; i < args.length; i++) {
            switch (args[i]) {
                case "--source":
                    if (i + 1 < args.length) source = args[++i];
                    break;
                case "--target":
                    if (i + 1 < args.length) target = args[++i];
                    break;
                case "--sql":
                    if (i + 1 < args.length) sql = args[++i];
                    break;
            }
        }

        if (source == null || target == null || sql == null) {
            return JsonOutput.error("Missing required arguments: --source, --target, --sql");
        }

        SqlRewriter rewriter = new SqlRewriter();
        RewriteResult result = rewriter.rewrite(sql, source, target);
        return JsonOutput.rewriteResult(result);
    }

    private static String handleBatch(String[] args) {
        String source = null, target = null, file = null;

        for (int i = 1; i < args.length; i++) {
            switch (args[i]) {
                case "--source":
                    if (i + 1 < args.length) source = args[++i];
                    break;
                case "--target":
                    if (i + 1 < args.length) target = args[++i];
                    break;
                case "--file":
                    if (i + 1 < args.length) file = args[++i];
                    break;
            }
        }

        if (source == null || target == null || file == null) {
            return JsonOutput.error("Missing required arguments: --source, --target, --file");
        }

        List<String> sqls = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (!line.isEmpty() && !line.startsWith("--")) {
                    sqls.add(line);
                }
            }
        } catch (IOException e) {
            return JsonOutput.error("Failed to read file: " + e.getMessage());
        }

        SqlRewriter rewriter = new SqlRewriter();
        List<RewriteResult> results = new ArrayList<>();
        for (String sql : sqls) {
            results.add(rewriter.rewrite(sql, source, target));
        }
        return JsonOutput.batchResult(results, source, target);
    }

    private static String handleValidate(String[] args) {
        String dialect = null, sql = null;

        for (int i = 1; i < args.length; i++) {
            switch (args[i]) {
                case "--dialect":
                    if (i + 1 < args.length) dialect = args[++i];
                    break;
                case "--sql":
                    if (i + 1 < args.length) sql = args[++i];
                    break;
            }
        }

        if (dialect == null || sql == null) {
            return JsonOutput.error("Missing required arguments: --dialect, --sql");
        }

        SqlRewriter rewriter = new SqlRewriter();
        boolean valid = rewriter.validate(sql, dialect);
        return JsonOutput.validateResult(valid, sql, dialect);
    }
}
