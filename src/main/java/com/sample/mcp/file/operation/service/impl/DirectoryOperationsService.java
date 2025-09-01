package com.sample.mcp.file.operation.service.impl;

import com.sample.mcp.file.operation.service.FileOperationService;
import com.sample.mcp.file.operation.util.ResponseHelper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.*;
import java.util.Comparator;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class DirectoryOperationsService implements FileOperationService {

    private static final Logger logger = LoggerFactory.getLogger(DirectoryOperationsService.class);
    private final String toolName;

    public DirectoryOperationsService(String toolName) {
        this.toolName = toolName;
    }

    @Override
    public Map<String, Object> execute(Map<String, Object> arguments) {
        try {
            switch (toolName) {
                case "create_directory":
                    return createDirectory(arguments);
                case "delete_directory":
                    return deleteDirectory(arguments);
                case "list_files":
                    return listFiles(arguments);
                default:
                    return ResponseHelper.createErrorResponse("Unknown tool: " + toolName);
            }
        } catch (Exception e) {
            logger.error("Error executing {}: {}", toolName, e.getMessage(), e);
            return ResponseHelper.createErrorResponse("Error executing " + toolName + ": " + e.getMessage());
        }
    }

    private Map<String, Object> createDirectory(Map<String, Object> arguments) {
        String directoryPath = (String) arguments.get("directoryPath");
        try {
            Files.createDirectories(Paths.get(directoryPath));
            return ResponseHelper.createSuccessResponse("Directory created: " + directoryPath, "");
        } catch (IOException e) {
            return ResponseHelper.createErrorResponse("Failed to create directory: " + e.getMessage());
        }
    }

    private Map<String, Object> deleteDirectory(Map<String, Object> arguments) {
        String directoryPath = (String) arguments.get("directoryPath");
        try {
            Path path = Paths.get(directoryPath);
            if (!Files.isDirectory(path)) {
                return ResponseHelper.createErrorResponse("Path is not a directory: " + directoryPath);
            }

            try (Stream<Path> paths = Files.walk(path)) {
                paths.sorted(Comparator.reverseOrder())
                     .map(Path::toFile)
                     .forEach(file -> {
                         if (!file.delete()) {
                             logger.error("Failed to delete: " + file.getAbsolutePath());
                         }
                     });
            }
            return ResponseHelper.createSuccessResponse("Directory deleted: " + directoryPath, "");
        } catch (IOException e) {
            return ResponseHelper.createErrorResponse("Failed to delete directory: " + e.getMessage());
        }
    }

    private Map<String, Object> listFiles(Map<String, Object> arguments) {
        String directoryPath = (String) arguments.get("directoryPath");
        Boolean recursive = (Boolean) arguments.get("recursive");
        Boolean includeHidden = (Boolean) arguments.get("includeHidden");
        
        boolean recursiveMode = recursive != null && recursive;
        boolean includeHiddenMode = includeHidden != null && includeHidden;

        try {
            Path path = Paths.get(directoryPath);
            if (!Files.exists(path)) {
                return ResponseHelper.createErrorResponse("Directory does not exist: " + directoryPath);
            }
            if (!Files.isDirectory(path)) {
                return ResponseHelper.createErrorResponse("Path is not a directory: " + directoryPath);
            }

            StringBuilder result = new StringBuilder();
            result.append("Contents of directory: ").append(directoryPath).append("\n");
            result.append("Recursive: ").append(recursiveMode).append("\n");
            result.append("Include Hidden: ").append(includeHiddenMode).append("\n\n");

            try (Stream<Path> paths = recursiveMode ? Files.walk(path) : Files.list(path)) {
                java.util.List<Path> allPaths = paths
                        .filter(p -> !p.equals(path)) // Exclude the root directory itself
                        .filter(p -> includeHiddenMode || !p.getFileName().toString().startsWith("."))
                        .sorted()
                        .collect(Collectors.toList());

                for (Path file : allPaths) {
                    String relativePath = recursiveMode ? path.relativize(file).toString() : file.getFileName().toString();
                    if (Files.isDirectory(file)) {
                        result.append("[DIR] ").append(relativePath).append("\n");
                    } else {
                        long size = Files.size(file);
                        result.append("[FILE] ").append(relativePath)
                              .append(" (").append(ResponseHelper.formatFileSize(size)).append(")\n");
                    }
                }
            }

            return ResponseHelper.createSuccessResponse("Directory listing completed", result.toString());
        } catch (IOException e) {
            return ResponseHelper.createErrorResponse("Failed to list directory: " + e.getMessage());
        }
    }

    @Override
    public String getToolName() {
        return toolName;
    }

    @Override
    public boolean isValidArguments(Map<String, Object> arguments) {
        switch (toolName) {
            case "create_directory":
            case "delete_directory":
            case "list_files":
                return arguments.containsKey("directoryPath");
            default:
                return false;
        }
    }
}
