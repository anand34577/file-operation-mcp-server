package com.sample.mcp.file.operation.service.impl;

import com.sample.mcp.file.operation.service.FileOperationService;
import com.sample.mcp.file.operation.util.ResponseHelper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.*;
import java.util.Map;
import java.util.stream.Stream;

public class FileMovementService implements FileOperationService {

    private static final Logger logger = LoggerFactory.getLogger(FileMovementService.class);
    private final String toolName;

    public FileMovementService(String toolName) {
        this.toolName = toolName;
    }

    @Override
    public Map<String, Object> execute(Map<String, Object> arguments) {
        try {
            switch (toolName) {
                case "copy_file":
                    return copyFile(arguments);
                case "move_file":
                    return moveFile(arguments);
                case "rename_file":
                case "rename_directory":
                    return renameItem(arguments);
                default:
                    return ResponseHelper.createErrorResponse("Unknown tool: " + toolName);
            }
        } catch (Exception e) {
            logger.error("Error executing {}: {}", toolName, e.getMessage(), e);
            return ResponseHelper.createErrorResponse("Error executing " + toolName + ": " + e.getMessage());
        }
    }

    private Map<String, Object> copyFile(Map<String, Object> arguments) {
        String sourcePath = (String) arguments.get("sourcePath");
        String destinationPath = (String) arguments.get("destinationPath");

        Path source = Paths.get(sourcePath);
        Path destination = Paths.get(destinationPath);

        try {
            if (!Files.exists(source)) {
                return ResponseHelper.createErrorResponse("Source path does not exist: " + sourcePath);
            }

            // Create parent directories if they don't exist
            if (destination.getParent() != null) {
                Files.createDirectories(destination.getParent());
            }

            if (Files.isDirectory(source)) {
                copyDirectory(source, destination);
                return ResponseHelper.createSuccessResponse("Directory copied successfully from " + sourcePath + " to " + destinationPath, "");
            } else {
                Files.copy(source, destination, StandardCopyOption.REPLACE_EXISTING);
                return ResponseHelper.createSuccessResponse("File copied successfully from " + sourcePath + " to " + destinationPath, "");
            }
        } catch (IOException e) {
            return ResponseHelper.createErrorResponse("Failed to copy: " + e.getMessage());
        }
    }

    private Map<String, Object> moveFile(Map<String, Object> arguments) {
        String sourcePath = (String) arguments.get("sourcePath");
        String destinationPath = (String) arguments.get("destinationPath");

        Path source = Paths.get(sourcePath);
        Path destination = Paths.get(destinationPath);

        try {
            if (!Files.exists(source)) {
                return ResponseHelper.createErrorResponse("Source path does not exist: " + sourcePath);
            }

            // Create parent directories if they don't exist
            if (destination.getParent() != null) {
                Files.createDirectories(destination.getParent());
            }

            Files.move(source, destination, StandardCopyOption.REPLACE_EXISTING);
            return ResponseHelper.createSuccessResponse("Moved successfully from " + sourcePath + " to " + destinationPath, "");
        } catch (IOException e) {
            return ResponseHelper.createErrorResponse("Failed to move: " + e.getMessage());
        }
    }

    private Map<String, Object> renameItem(Map<String, Object> arguments) {
        String oldPath = (String) arguments.get("oldPath");
        String newPath = (String) arguments.get("newPath");

        try {
            Files.move(Paths.get(oldPath), Paths.get(newPath), StandardCopyOption.REPLACE_EXISTING);
            String itemType = toolName.contains("directory") ? "Directory" : "File";
            return ResponseHelper.createSuccessResponse(itemType + " renamed successfully from " + oldPath + " to " + newPath, "");
        } catch (IOException e) {
            return ResponseHelper.createErrorResponse("Failed to rename: " + e.getMessage());
        }
    }

    private void copyDirectory(Path source, Path destination) throws IOException {
        try (Stream<Path> paths = Files.walk(source)) {
            paths.forEach(sourcePath -> {
                try {
                    Path destPath = destination.resolve(source.relativize(sourcePath));
                    if (Files.isDirectory(sourcePath)) {
                        Files.createDirectories(destPath);
                    } else {
                        Files.copy(sourcePath, destPath, StandardCopyOption.REPLACE_EXISTING);
                    }
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            });
        }
    }

    @Override
    public String getToolName() {
        return toolName;
    }

    @Override
    public boolean isValidArguments(Map<String, Object> arguments) {
        switch (toolName) {
            case "copy_file":
            case "move_file":
                return arguments.containsKey("sourcePath") && arguments.containsKey("destinationPath");
            case "rename_file":
            case "rename_directory":
                return arguments.containsKey("oldPath") && arguments.containsKey("newPath");
            default:
                return false;
        }
    }
}
