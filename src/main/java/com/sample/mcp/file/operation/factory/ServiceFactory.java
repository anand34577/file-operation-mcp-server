package com.sample.mcp.file.operation.factory;

import com.sample.mcp.file.operation.service.FileOperationService;
import com.sample.mcp.file.operation.service.impl.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Collections;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Factory for creating file operation services
 */
public class ServiceFactory {

    private static final Logger logger = LoggerFactory.getLogger(ServiceFactory.class);
    private static final Map<String, FileOperationService> serviceCache = new ConcurrentHashMap<>();

    static {
        initializeServices();
    }

    private static void initializeServices() {
        // Basic file operations
        registerService(new BasicFileOperationsService("read_file"));
        registerService(new BasicFileOperationsService("create_file"));
        registerService(new BasicFileOperationsService("write_file"));
        registerService(new BasicFileOperationsService("delete_file"));

        // Directory operations
        registerService(new DirectoryOperationsService("create_directory"));
        registerService(new DirectoryOperationsService("delete_directory"));
        registerService(new DirectoryOperationsService("list_files"));

        // File movement and copying
        registerService(new FileMovementService("copy_file"));
        registerService(new FileMovementService("move_file"));
        registerService(new FileMovementService("rename_file"));
        registerService(new FileMovementService("rename_directory"));

        // File information and search
        registerService(new FileInfoService("find_file"));
        registerService(new FileInfoService("get_file_info"));
        registerService(new SearchService("search_files"));

        // Advanced operations
        registerService(new AdvancedFileOperationsService("read_file_with_line_numbers"));
        registerService(new AdvancedFileOperationsService("calculate_checksum"));
        registerService(new AdvancedFileOperationsService("get_directory_size"));
        registerService(new AdvancedFileOperationsService("create_archive"));
        registerService(new AdvancedFileOperationsService("count_lines"));

        // Text processing
        registerService(new TextProcessingService("find_in_file"));
        registerService(new TextProcessingService("replace_in_file"));
        registerService(new TextProcessingService("compare_files"));

        // Batch operations
        registerService(new BatchOperationsService("batch_rename"));

        // Structured data operations
        registerService(new StructuredDataService("read_json"));
        registerService(new StructuredDataService("validate_json"));
        registerService(new StructuredDataService("read_csv"));

        logger.info("Initialized {} file operation services", serviceCache.size());
    }

    private static void registerService(FileOperationService service) {
        serviceCache.put(service.getToolName(), service);
        logger.debug("Registered service for tool: {}", service.getToolName());
    }

    public static Optional<FileOperationService> getService(String toolName) {
        return Optional.ofNullable(serviceCache.get(toolName));
    }

    public static Set<String> getAvailableTools() {
        return Collections.unmodifiableSet(serviceCache.keySet());
    }
}
