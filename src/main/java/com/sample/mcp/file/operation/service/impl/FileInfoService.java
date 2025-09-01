package com.sample.mcp.file.operation.service.impl;

import com.sample.mcp.file.operation.service.FileOperationService;
import com.sample.mcp.file.operation.util.ResponseHelper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Map;

public class FileInfoService implements FileOperationService {

    private static final Logger logger = LoggerFactory.getLogger(FileInfoService.class);
    private final String toolName;

    public FileInfoService(String toolName) {
        this.toolName = toolName;
    }

    @Override
    public Map<String, Object> execute(Map<String, Object> arguments) {
        try {
            switch (toolName) {
                case "find_file":
                    return findFile(arguments);
                case "get_file_info":
                    return getFileInfo(arguments);
                default:
                    return ResponseHelper.createErrorResponse("Unknown tool: " + toolName);
            }
        } catch (Exception e) {
            logger.error("Error executing {}: {}", toolName, e.getMessage(), e);
            return ResponseHelper.createErrorResponse("Error executing " + toolName + ": " + e.getMessage());
        }
    }

    private Map<String, Object> findFile(Map<String, Object> arguments) {
        String filePath = (String) arguments.get("filePath");
        Path path = Paths.get(filePath);
        
        boolean exists = Files.exists(path);
        boolean isFile = Files.isRegularFile(path);
        boolean isDirectory = Files.isDirectory(path);
        boolean isSymLink = Files.isSymbolicLink(path);
        boolean isHidden = false;
        
        try {
            isHidden = Files.isHidden(path);
        } catch (IOException e) {
            logger.warn("Could not determine if file is hidden: {}", e.getMessage());
        }
        
        String result = String.format(
            "Path: %s\nExists: %s\nIs File: %s\nIs Directory: %s\nIs Symbolic Link: %s\nIs Hidden: %s",
            filePath, exists, isFile, isDirectory, isSymLink, isHidden
        );
        
        if (exists) {
            try {
                boolean readable = Files.isReadable(path);
                boolean writable = Files.isWritable(path);
                boolean executable = Files.isExecutable(path);
                
                result += String.format("\nReadable: %s\nWritable: %s\nExecutable: %s", readable, writable, executable);
            } catch (Exception e) {
                logger.warn("Could not determine file permissions: {}", e.getMessage());
            }
        }
        
        return ResponseHelper.createSuccessResponse("File search completed", result);
    }

    private Map<String, Object> getFileInfo(Map<String, Object> arguments) {
        String filePath = (String) arguments.get("filePath");
        try {
            Path path = Paths.get(filePath);
            if (!Files.exists(path)) {
                return ResponseHelper.createErrorResponse("File does not exist: " + filePath);
            }

            BasicFileAttributes attrs = Files.readAttributes(path, BasicFileAttributes.class);
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

            StringBuilder result = new StringBuilder();
            result.append("File Information for: ").append(filePath).append("\n\n");
            result.append("Type: ").append(Files.isDirectory(path) ? "Directory" : "File").append("\n");
            
            if (Files.isRegularFile(path)) {
                result.append("Size: ").append(ResponseHelper.formatFileSize(attrs.size())).append("\n");
            }
            
            result.append("Created: ").append(dateFormat.format(new Date(attrs.creationTime().toMillis()))).append("\n");
            result.append("Modified: ").append(dateFormat.format(new Date(attrs.lastModifiedTime().toMillis()))).append("\n");
            result.append("Last Accessed: ").append(dateFormat.format(new Date(attrs.lastAccessTime().toMillis()))).append("\n");
            
            // Permissions
            result.append("Readable: ").append(Files.isReadable(path)).append("\n");
            result.append("Writable: ").append(Files.isWritable(path)).append("\n");
            result.append("Executable: ").append(Files.isExecutable(path)).append("\n");
            
            try {
                result.append("Hidden: ").append(Files.isHidden(path)).append("\n");
            } catch (IOException e) {
                result.append("Hidden: Unknown\n");
            }
            
            result.append("Symbolic Link: ").append(Files.isSymbolicLink(path)).append("\n");
            
            // File key (unique identifier)
            Object fileKey = attrs.fileKey();
            if (fileKey != null) {
                result.append("File Key: ").append(fileKey.toString()).append("\n");
            }

            return ResponseHelper.createSuccessResponse("File information retrieved", result.toString());
        } catch (IOException e) {
            return ResponseHelper.createErrorResponse("Failed to get file info: " + e.getMessage());
        }
    }

    @Override
    public String getToolName() {
        return toolName;
    }

    @Override
    public boolean isValidArguments(Map<String, Object> arguments) {
        switch (toolName) {
            case "find_file":
            case "get_file_info":
                return arguments.containsKey("filePath");
            default:
                return false;
        }
    }
}
