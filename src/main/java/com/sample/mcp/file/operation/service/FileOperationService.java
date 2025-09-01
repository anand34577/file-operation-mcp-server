package com.sample.mcp.file.operation.service;

import java.util.Map;

/**
 * Interface for all file operation services
 */
public interface FileOperationService {
    Map<String, Object> execute(Map<String, Object> arguments);
    String getToolName();
    boolean isValidArguments(Map<String, Object> arguments);
}
