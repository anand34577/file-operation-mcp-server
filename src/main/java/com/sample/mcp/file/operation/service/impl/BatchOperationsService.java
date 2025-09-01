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
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class BatchOperationsService implements FileOperationService {

    private static final Logger logger = LoggerFactory.getLogger(BatchOperationsService.class);
    private final String toolName;

    public BatchOperationsService(String toolName) {
        this.toolName = toolName;
    }

    @Override
    public Map<String, Object> execute(Map<String, Object> arguments) {
        try {
            if ("batch_rename".equals(toolName)) {
                return batchRename(arguments);
            } else {
                return ResponseHelper.createErrorResponse("Unknown tool: " + toolName);
            }
        } catch (Exception e) {
            logger.error("Error executing {}: {}", toolName, e.getMessage(), e);
            return ResponseHelper.createErrorResponse("Error executing " + toolName + ": " + e.getMessage());
        }
    }

    private Map<String, Object> batchRename(Map<String, Object> arguments) {
        String directoryPath = (String) arguments.get("directoryPath");
        String pattern = (String) arguments.get("pattern");
        String replacement = (String) arguments.get("replacement");
        Boolean preview = (Boolean) arguments.get("preview");

        boolean previewMode = preview == null || preview; // Default to preview mode

        try {
            Path directory = Paths.get(directoryPath);
            if (!Files.exists(directory) || !Files.isDirectory(directory)) {
                return ResponseHelper.createErrorResponse("Directory does not exist: " + directoryPath);
            }

            Pattern renamePattern = Pattern.compile(pattern);
            List<RenameOperation> operations = new ArrayList<>();

            try (Stream<Path> files = Files.list(directory)) {
                List<Path> fileList = files
                    .filter(Files::isRegularFile)
                    .collect(Collectors.toList());

                for (Path file : fileList) {
                    String fileName = file.getFileName().toString();
                    Matcher matcher = renamePattern.matcher(fileName);
                    
                    if (matcher.find()) {
                        String newFileName = matcher.replaceAll(replacement);
                        if (!fileName.equals(newFileName)) {
                            Path newPath = file.getParent().resolve(newFileName);
                            operations.add(new RenameOperation(file, newPath, fileName, newFileName));
                        }
                    }
                }
            }

            StringBuilder result = new StringBuilder();
            result.append("Batch Rename Operation\n");
            result.append("Directory: ").append(directoryPath).append("\n");
            result.append("Pattern: ").append(pattern).append("\n");
            result.append("Replacement: ").append(replacement).append("\n");
            result.append("Preview Mode: ").append(previewMode).append("\n\n");

            if (operations.isEmpty()) {
                result.append("No files found matching the pattern.\n");
            } else {
                result.append("Files to be renamed (").append(operations.size()).append("):\n\n");

                int successful = 0;
                int failed = 0;

                for (RenameOperation op : operations) {
                    if (previewMode) {
                        result.append("PREVIEW: ").append(op.oldName).append(" → ").append(op.newName).append("\n");
                    } else {
                        try {
                            if (Files.exists(op.newPath)) {
                                result.append("SKIPPED: ").append(op.oldName).append(" → ").append(op.newName)
                                      .append(" (destination already exists)\n");
                                failed++;
                            } else {
                                Files.move(op.oldPath, op.newPath);
                                result.append("SUCCESS: ").append(op.oldName).append(" → ").append(op.newName).append("\n");
                                successful++;
                            }
                        } catch (IOException e) {
                            result.append("FAILED: ").append(op.oldName).append(" → ").append(op.newName)
                                  .append(" (").append(e.getMessage()).append(")\n");
                            failed++;
                        }
                    }
                }

                if (!previewMode) {
                    result.append("\nSummary: ").append(successful).append(" successful, ").append(failed).append(" failed\n");
                } else {
                    result.append("\nTo execute these changes, set 'preview' to false.\n");
                }
            }

            return ResponseHelper.createSuccessResponse("Batch rename operation completed", result.toString());
        } catch (IOException e) {
            return ResponseHelper.createErrorResponse("Failed to perform batch rename: " + e.getMessage());
        }
    }

    @Override
    public String getToolName() {
        return toolName;
    }

    @Override
    public boolean isValidArguments(Map<String, Object> arguments) {
        if ("batch_rename".equals(toolName)) {
            return arguments.containsKey("directoryPath") && 
                   arguments.containsKey("pattern") && 
                   arguments.containsKey("replacement");
        }
        return false;
    }

    // Helper class for rename operations
    private static class RenameOperation {
        final Path oldPath;
        final Path newPath;
        final String oldName;
        final String newName;

        RenameOperation(Path oldPath, Path newPath, String oldName, String newName) {
            this.oldPath = oldPath;
            this.newPath = newPath;
            this.oldName = oldName;
            this.newName = newName;
        }
    }
}
