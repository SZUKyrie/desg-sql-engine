package com.desg.sqlengine.cli;

import com.desg.sqlengine.rewrite.RewriteResult;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.util.List;

public class JsonOutput {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    public static String meta() {
        ObjectNode node = MAPPER.createObjectNode();
        node.put("name", "desg-sql-engine");
        node.put("version", "1.0.0");
        ArrayNode dialects = node.putArray("supportedDialects");
        dialects.add("mysql");
        dialects.add("postgresql");
        dialects.add("oracle");
        ArrayNode features = node.putArray("features");
        features.add("rewrite");
        features.add("batch");
        features.add("validate");
        node.put("calciteVersion", "1.37.0");
        return toJson(node);
    }

    public static String error(String message) {
        ObjectNode node = MAPPER.createObjectNode();
        node.put("error", message);
        return toJson(node);
    }

    public static String rewriteResult(RewriteResult result) {
        ObjectNode node = MAPPER.createObjectNode();
        if (result.isSuccess()) {
            node.put("status", "success");
            node.put("sourceDialect", result.getSourceDialect());
            node.put("targetDialect", result.getTargetDialect());
            node.put("originalSql", result.getOriginalSql());
            node.put("rewrittenSql", result.getRewrittenSql());
            ArrayNode warnings = node.putArray("warnings");
            for (String w : result.getWarnings()) {
                warnings.add(w);
            }
            node.put("parseTimeMs", result.getParseTimeMs());
            node.put("rewriteTimeMs", result.getRewriteTimeMs());
        } else {
            node.put("status", "error");
            node.put("error", result.getErrorMessage());
            node.put("sourceDialect", result.getSourceDialect());
            node.put("targetDialect", result.getTargetDialect());
            node.put("originalSql", result.getOriginalSql());
        }
        return toJson(node);
    }

    public static String batchResult(List<RewriteResult> results, String source, String target) {
        ObjectNode root = MAPPER.createObjectNode();
        root.put("status", "success");
        root.put("sourceDialect", source);
        root.put("targetDialect", target);

        ArrayNode arr = root.putArray("results");
        int succeeded = 0, failed = 0;
        for (int i = 0; i < results.size(); i++) {
            RewriteResult r = results.get(i);
            ObjectNode item = MAPPER.createObjectNode();
            item.put("index", i);
            item.put("status", r.isSuccess() ? "success" : "error");
            item.put("originalSql", r.getOriginalSql());
            if (r.isSuccess()) {
                item.put("rewrittenSql", r.getRewrittenSql());
                succeeded++;
            } else {
                item.put("error", r.getErrorMessage());
                failed++;
            }
            arr.add(item);
        }

        ObjectNode summary = MAPPER.createObjectNode();
        root.set("summary", summary);
        summary.put("total", results.size());
        summary.put("succeeded", succeeded);
        summary.put("failed", failed);

        return toJson(root);
    }

    public static String validateResult(boolean valid, String sql, String dialect) {
        ObjectNode node = MAPPER.createObjectNode();
        node.put("status", "success");
        node.put("valid", valid);
        node.put("dialect", dialect);
        node.put("sql", sql);
        return toJson(node);
    }

    private static String toJson(ObjectNode node) {
        try {
            return MAPPER.writeValueAsString(node);
        } catch (JsonProcessingException e) {
            return "{\"error\":\"JSON serialization failed: " + e.getMessage() + "\"}";
        }
    }
}
