package com.sample.mcp.file.operation.util;

import java.util.*;

/**
 * Utility class for creating consistent response formats
 */
public class ResponseHelper {

    /**
     * Placeholder comment for documentation.
     */
    
    
    public static Map<String, Object> createSuccessResponse(String message, String content) {
        Map<String, Object> response = new HashMap<>();
        List<Map<String, Object>> contentList = new ArrayList<>();
        Map<String, Object> textContent = new HashMap<>();
        textContent.put("type", "text");
        textContent.put("text", message + (content.isEmpty() ? "" : "\n\n" + content));
        contentList.add(textContent);
        response.put("content", contentList);
        response.put("isError", false);
        return response;
    }
    
    public static Map<String, Object> createErrorResponse(String errorMessage) {
        Map<String, Object> response = new HashMap<>();
        List<Map<String, Object>> contentList = new ArrayList<>();
        Map<String, Object> textContent = new HashMap<>();
        textContent.put("type", "text");
        textContent.put("text", "ERROR: " + errorMessage);
        contentList.add(textContent);
        response.put("content", contentList);
        response.put("isError", true);
        return response;
    }
    
    public static String formatFileSize(long size) {
        if (size < 1024) return size + " B";
        if (size < 1024 * 1024) return String.format("%.1f KB", size / 1024.0);
        if (size < 1024 * 1024 * 1024) return String.format("%.1f MB", size / (1024.0 * 1024));
        return String.format("%.1f GB", size / (1024.0 * 1024 * 1024));
    }
}
