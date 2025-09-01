package com.sample.mcp.file.operation.service.impl;

import com.sample.mcp.file.operation.service.FileOperationService;
import com.sample.mcp.file.operation.util.ResponseHelper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.Map;

/**
 * Service for basic file operations (read, write, create, delete)
 */
public class BasicFileOperationsService implements FileOperationService {

    private static final Logger logger = LoggerFactory.getLogger(BasicFileOperationsService.class);
    private final String toolName;

    public BasicFileOperationsService(String toolName) {
        this.toolName = toolName;
    }

    @Override
    public Map<String, Object> execute(Map<String, Object> arguments) {
        try {
            switch (toolName) {
                case "read_file":
                    return readFile(arguments);
                case "create_file":
                    return createFile(arguments);
                case "write_file":
                    return writeFile(arguments);
                case "delete_file":
                    return deleteFile(arguments);
                default:
                    return ResponseHelper.createErrorResponse("Unknown tool: " + toolName);
            }
        } catch (Exception e) {
            logger.error("Error executing {}: {}", toolName, e.getMessage(), e);
            return ResponseHelper.createErrorResponse("Error executing " + toolName + ": " + e.getMessage());
        }
    }

    private Map<String, Object> readFile(Map<String, Object> arguments) {
        String filePath = (String) arguments.get("filePath");
        try {
            String content = Files.readString(Paths.get(filePath));
            return ResponseHelper.createSuccessResponse("File read successfully", content);
        } catch (IOException e) {
            return ResponseHelper.createErrorResponse("Failed to read file: " + e.getMessage());
        }
    }

    private Map<String, Object> createFile(Map<String, Object> arguments) {
        String filePath = (String) arguments.get("filePath");
        String content = (String) arguments.get("content");

        try {
            Path path = Paths.get(filePath);
            if (path.getParent() != null) {
                Files.createDirectories(path.getParent());
            }
            Files.writeString(path, content);
            return ResponseHelper.createSuccessResponse("File created successfully: " + filePath, "");
        } catch (IOException e) {
            return ResponseHelper.createErrorResponse("Failed to create file: " + e.getMessage());
        }
    }

    private Map<String, Object> writeFile(Map<String, Object> arguments) {
        String filePath = (String) arguments.get("filePath");
        String content = (String) arguments.get("content");
        Boolean append = (Boolean) arguments.get("append");
        boolean appendMode = append != null && append;

        try {
            Path path = Paths.get(filePath);
            if (appendMode) {
                Files.writeString(path, content, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
            } else {
                Files.writeString(path, content);
            }
            return ResponseHelper.createSuccessResponse("Data written to file: " + filePath, "");
        } catch (IOException e) {
            return ResponseHelper.createErrorResponse("Failed to write to file: " + e.getMessage());
        }
    }

    private Map<String, Object> deleteFile(Map<String, Object> arguments) {
        String filePath = (String) arguments.get("filePath");
        try {
            boolean deleted = Files.deleteIfExists(Paths.get(filePath));
            if (deleted) {
                return ResponseHelper.createSuccessResponse("File deleted: " + filePath, "");
            } else {
                return ResponseHelper.createSuccessResponse("File not found: " + filePath, "");
            }
        } catch (IOException e) {
            return ResponseHelper.createErrorResponse("Failed to delete file: " + e.getMessage());
        }
    }

    @Override
    public String getToolName() {
        return toolName;
    }

    @Override
    public boolean isValidArguments(Map<String, Object> arguments) {
        switch (toolName) {
            case "read_file":
            case "delete_file":
                return arguments.containsKey("filePath");
            case "create_file":
            case "write_file":
                return arguments.containsKey("filePath") && arguments.containsKey("content");
            default:
                return false;
        }
    }
}
