package com.desg.sqlengine.rewrite;

import java.util.ArrayList;
import java.util.List;

public class RewriteResult {

    private final boolean success;
    private final String sourceDialect;
    private final String targetDialect;
    private final String originalSql;
    private final String rewrittenSql;
    private final String errorMessage;
    private final List<String> warnings;
    private final long parseTimeMs;
    private final long rewriteTimeMs;

    private RewriteResult(boolean success, String sourceDialect, String targetDialect,
                          String originalSql, String rewrittenSql, String errorMessage,
                          List<String> warnings, long parseTimeMs, long rewriteTimeMs) {
        this.success = success;
        this.sourceDialect = sourceDialect;
        this.targetDialect = targetDialect;
        this.originalSql = originalSql;
        this.rewrittenSql = rewrittenSql;
        this.errorMessage = errorMessage;
        this.warnings = warnings != null ? warnings : new ArrayList<>();
        this.parseTimeMs = parseTimeMs;
        this.rewriteTimeMs = rewriteTimeMs;
    }

    public static RewriteResult success(String sourceDialect, String targetDialect,
                                        String originalSql, String rewrittenSql,
                                        List<String> warnings, long parseTimeMs, long rewriteTimeMs) {
        return new RewriteResult(true, sourceDialect, targetDialect,
                originalSql, rewrittenSql, null, warnings, parseTimeMs, rewriteTimeMs);
    }

    public static RewriteResult failure(String sourceDialect, String targetDialect,
                                        String originalSql, String errorMessage) {
        return new RewriteResult(false, sourceDialect, targetDialect,
                originalSql, null, errorMessage, null, 0, 0);
    }

    public boolean isSuccess() { return success; }
    public String getSourceDialect() { return sourceDialect; }
    public String getTargetDialect() { return targetDialect; }
    public String getOriginalSql() { return originalSql; }
    public String getRewrittenSql() { return rewrittenSql; }
    public String getErrorMessage() { return errorMessage; }
    public List<String> getWarnings() { return warnings; }
    public long getParseTimeMs() { return parseTimeMs; }
    public long getRewriteTimeMs() { return rewriteTimeMs; }
}
