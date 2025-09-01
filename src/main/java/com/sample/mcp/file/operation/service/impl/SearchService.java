package com.sample.mcp.file.operation.service.impl;

import com.sample.mcp.file.operation.service.FileOperationService;
import com.sample.mcp.file.operation.util.ResponseHelper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class SearchService implements FileOperationService {

    private static final Logger logger = LoggerFactory.getLogger(SearchService.class);
    private final String toolName;

    public SearchService(String toolName) {
        this.toolName = toolName;
    }

    @Override
    public Map<String, Object> execute(Map<String, Object> arguments) {
        try {
            if ("search_files".equals(toolName)) {
                return searchFiles(arguments);
            } else {
                return ResponseHelper.createErrorResponse("Unknown tool: " + toolName);
            }
        } catch (Exception e) {
            logger.error("Error executing {}: {}", toolName, e.getMessage(), e);
            return ResponseHelper.createErrorResponse("Error executing " + toolName + ": " + e.getMessage());
        }
    }

    private Map<String, Object> searchFiles(Map<String, Object> arguments) {
        String directoryPath = (String) arguments.get("directoryPath");
        String pattern = (String) arguments.get("pattern");
        Boolean recursive = (Boolean) arguments.get("recursive");
        Boolean caseSensitive = (Boolean) arguments.get("caseSensitive");

        boolean recursiveMode = recursive != null && recursive;
        boolean caseSensitiveMode = caseSensitive != null && caseSensitive;

        try {
            Path path = Paths.get(directoryPath);
            if (!Files.exists(path) || !Files.isDirectory(path)) {
                return ResponseHelper.createErrorResponse("Directory does not exist: " + directoryPath);
            }

            int patternFlags = caseSensitiveMode ? 0 : Pattern.CASE_INSENSITIVE;
            Pattern searchPattern = Pattern.compile(pattern, patternFlags);
            List<Path> matchingFiles = new ArrayList<>();

            try (Stream<Path> paths = recursiveMode ? Files.walk(path) : Files.list(path)) {
                matchingFiles = paths
                    .filter(p -> !Files.isDirectory(p) || !p.equals(path)) // Include files and subdirectories but not the search root
                    .filter(p -> searchPattern.matcher(p.getFileName().toString()).find())
                    .sorted()
                    .collect(Collectors.toList());
            }

            StringBuilder result = new StringBuilder();
            result.append("Search Results in: ").append(directoryPath).append("\n");
            result.append("Pattern: ").append(pattern).append("\n");
            result.append("Recursive: ").append(recursiveMode).append("\n");
            result.append("Case Sensitive: ").append(caseSensitiveMode).append("\n\n");

            if (matchingFiles.isEmpty()) {
                result.append("No files found matching the pattern.\n");
            } else {
                result.append("Found ").append(matchingFiles.size()).append(" matching files:\n\n");
                for (Path file : matchingFiles) {
                    String type = Files.isDirectory(file) ? "[DIR]" : "[FILE]";
                    String relativePath = recursiveMode ? path.relativize(file).toString() : file.getFileName().toString();
                    result.append(type).append(" ").append(relativePath);
                    
                    if (Files.isRegularFile(file)) {
                        try {
                            long size = Files.size(file);
                            result.append(" (").append(ResponseHelper.formatFileSize(size)).append(")");
                        } catch (IOException e) {
                            logger.warn("Could not get size for file: " + file, e);
                        }
                    }
                    result.append("\n");
                }
            }

            return ResponseHelper.createSuccessResponse("File search completed", result.toString());
        } catch (IOException e) {
            return ResponseHelper.createErrorResponse("Failed to search files: " + e.getMessage());
        }
    }

    @Override
    public String getToolName() {
        return toolName;
    }

    @Override
    public boolean isValidArguments(Map<String, Object> arguments) {
        if ("search_files".equals(toolName)) {
            return arguments.containsKey("directoryPath") && arguments.containsKey("pattern");
        }
        return false;
    }
}
