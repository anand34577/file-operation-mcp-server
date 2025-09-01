package com.sample.mcp.file.operation.service.impl;

import com.sample.mcp.file.operation.service.FileOperationService;
import com.sample.mcp.file.operation.util.ResponseHelper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.*;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

public class AdvancedFileOperationsService implements FileOperationService {

    private static final Logger logger = LoggerFactory.getLogger(AdvancedFileOperationsService.class);
    private final String toolName;

    public AdvancedFileOperationsService(String toolName) {
        this.toolName = toolName;
    }

    @Override
    public Map<String, Object> execute(Map<String, Object> arguments) {
        try {
            switch (toolName) {
                case "read_file_with_line_numbers":
                    return readFileWithLineNumbers(arguments);
                case "calculate_checksum":
                    return calculateChecksum(arguments);
                case "get_directory_size":
                    return getDirectorySize(arguments);
                case "create_archive":
                    return createArchive(arguments);
                case "count_lines":
                    return countLines(arguments);
                default:
                    return ResponseHelper.createErrorResponse("Unknown tool: " + toolName);
            }
        } catch (Exception e) {
            logger.error("Error executing {}: {}", toolName, e.getMessage(), e);
            return ResponseHelper.createErrorResponse("Error executing " + toolName + ": " + e.getMessage());
        }
    }

    private Map<String, Object> readFileWithLineNumbers(Map<String, Object> arguments) {
        String filePath = (String) arguments.get("filePath");
        Integer startLine = (Integer) arguments.get("startLine");
        Integer endLine = (Integer) arguments.get("endLine");

        int start = startLine != null ? Math.max(1, startLine) : 1;

        try {
            List<String> lines = Files.readAllLines(Paths.get(filePath));
            int totalLines = lines.size();
            int end = endLine != null ? Math.min(totalLines, endLine) : totalLines;

            if (start > totalLines) {
                return ResponseHelper.createErrorResponse("Start line (" + start + ") is greater than total lines (" + totalLines + ")");
            }

            StringBuilder result = new StringBuilder();
            result.append("File: ").append(filePath).append("\n");
            result.append("Total lines: ").append(totalLines).append("\n");
            result.append("Showing lines ").append(start).append(" to ").append(end).append("\n\n");

            for (int i = start - 1; i < end; i++) {
                result.append(String.format("%4d: %s\n", i + 1, lines.get(i)));
            }

            return ResponseHelper.createSuccessResponse("File read with line numbers", result.toString());
        } catch (IOException e) {
            return ResponseHelper.createErrorResponse("Failed to read file: " + e.getMessage());
        }
    }

    private Map<String, Object> calculateChecksum(Map<String, Object> arguments) {
        String filePath = (String) arguments.get("filePath");
        String algorithm = (String) arguments.get("algorithm");

        if (algorithm == null) {
            algorithm = "SHA256";
        }

        try {
            Path path = Paths.get(filePath);
            if (!Files.exists(path) || !Files.isRegularFile(path)) {
                return ResponseHelper.createErrorResponse("File does not exist or is not a regular file: " + filePath);
            }

            MessageDigest digest = MessageDigest.getInstance(algorithm.toUpperCase());
            byte[] fileBytes = Files.readAllBytes(path);
            byte[] hashBytes = digest.digest(fileBytes);

            StringBuilder hexString = new StringBuilder();
            for (byte b : hashBytes) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }

            String result = String.format("File: %s\nSize: %s\nAlgorithm: %s\nChecksum: %s",
                filePath, ResponseHelper.formatFileSize(Files.size(path)), algorithm.toUpperCase(), hexString.toString());

            return ResponseHelper.createSuccessResponse("Checksum calculated", result);
        } catch (IOException e) {
            return ResponseHelper.createErrorResponse("Failed to read file: " + e.getMessage());
        } catch (NoSuchAlgorithmException e) {
            return ResponseHelper.createErrorResponse("Unsupported algorithm: " + algorithm);
        }
    }

    private Map<String, Object> getDirectorySize(Map<String, Object> arguments) {
        String directoryPath = (String) arguments.get("directoryPath");
        Boolean includeHidden = (Boolean) arguments.get("includeHidden");
        
        boolean includeHiddenMode = includeHidden != null && includeHidden;

        try {
            Path path = Paths.get(directoryPath);
            if (!Files.exists(path) || !Files.isDirectory(path)) {
                return ResponseHelper.createErrorResponse("Directory does not exist: " + directoryPath);
            }

            long totalSize = 0;
            long fileCount = 0;
            long dirCount = 0;

            try (Stream<Path> paths = Files.walk(path)) {
                List<Path> allPaths = paths.collect(Collectors.toList());
                for (Path p : allPaths) {
                    if (!includeHiddenMode && p.getFileName().toString().startsWith(".")) {
                        continue;
                    }
                    
                    if (Files.isRegularFile(p)) {
                        totalSize += Files.size(p);
                        fileCount++;
                    } else if (Files.isDirectory(p) && !p.equals(path)) {
                        dirCount++;
                    }
                }
            }

            String result = String.format(
                "Directory: %s\n\nTotal Size: %s\nFiles: %d\nSubdirectories: %d\nInclude Hidden: %s",
                directoryPath, ResponseHelper.formatFileSize(totalSize), fileCount, dirCount, includeHiddenMode
            );

            return ResponseHelper.createSuccessResponse("Directory size calculated", result);
        } catch (IOException e) {
            return ResponseHelper.createErrorResponse("Failed to calculate directory size: " + e.getMessage());
        }
    }

    private Map<String, Object> createArchive(Map<String, Object> arguments) {
        String sourcePath = (String) arguments.get("sourcePath");
        String archivePath = (String) arguments.get("archivePath");
        Integer compressionLevel = (Integer) arguments.get("compressionLevel");

        int compression = compressionLevel != null ? Math.max(0, Math.min(9, compressionLevel)) : 6;

        try {
            Path source = Paths.get(sourcePath);
            Path archive = Paths.get(archivePath);

            if (!Files.exists(source)) {
                return ResponseHelper.createErrorResponse("Source path does not exist: " + sourcePath);
            }

            // Create parent directories for archive
            if (archive.getParent() != null) {
                Files.createDirectories(archive.getParent());
            }

            try (ZipOutputStream zos = new ZipOutputStream(Files.newOutputStream(archive))) {
                zos.setLevel(compression);
                
                if (Files.isDirectory(source)) {
                    zipDirectory(source, source, zos);
                } else {
                    zipFile(source, source.getFileName().toString(), zos);
                }
            }

            long archiveSize = Files.size(archive);
            String result = String.format("Archive created: %s\nSize: %s\nCompression Level: %d",
                archivePath, ResponseHelper.formatFileSize(archiveSize), compression);

            return ResponseHelper.createSuccessResponse("Archive created successfully", result);
        } catch (IOException e) {
            return ResponseHelper.createErrorResponse("Failed to create archive: " + e.getMessage());
        }
    }

    private Map<String, Object> countLines(Map<String, Object> arguments) {
        String filePath = (String) arguments.get("filePath");
        try {
            Path path = Paths.get(filePath);
            if (!Files.exists(path) || !Files.isRegularFile(path)) {
                return ResponseHelper.createErrorResponse("File does not exist or is not a regular file: " + filePath);
            }

            String content = Files.readString(path);
            long lineCount = Files.lines(path).count();
            long charCount = content.length();
            long wordCount = content.trim().isEmpty() ? 0 : content.split("\\s+").length;
            long byteCount = Files.size(path);

            String result = String.format(
                "File: %s\n\nLines: %d\nWords: %d\nCharacters: %d\nBytes: %s",
                filePath, lineCount, wordCount, charCount, ResponseHelper.formatFileSize(byteCount)
            );

            return ResponseHelper.createSuccessResponse("Text analysis completed", result);
        } catch (IOException e) {
            return ResponseHelper.createErrorResponse("Failed to analyze file: " + e.getMessage());
        }
    }

    // Helper methods
    private void zipDirectory(Path sourceDir, Path rootDir, ZipOutputStream zos) throws IOException {
        try (Stream<Path> paths = Files.walk(sourceDir)) {
            paths.filter(path -> !Files.isDirectory(path))
                  .forEach(path -> {
                      try {
                          String relativePath = rootDir.relativize(path).toString();
                          zipFile(path, relativePath, zos);
                      } catch (IOException e) {
                          throw new RuntimeException(e);
                      }
                  });
        }
    }

    private void zipFile(Path file, String entryName, ZipOutputStream zos) throws IOException {
        ZipEntry entry = new ZipEntry(entryName);
        zos.putNextEntry(entry);
        Files.copy(file, zos);
        zos.closeEntry();
    }

    @Override
    public String getToolName() {
        return toolName;
    }

    @Override
    public boolean isValidArguments(Map<String, Object> arguments) {
        switch (toolName) {
            case "read_file_with_line_numbers":
            case "calculate_checksum":
            case "count_lines":
                return arguments.containsKey("filePath");
            case "get_directory_size":
                return arguments.containsKey("directoryPath");
            case "create_archive":
                return arguments.containsKey("sourcePath") && arguments.containsKey("archivePath");
            default:
                return false;
        }
    }
}
