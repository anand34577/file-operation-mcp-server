package com.sample.mcp.file.operation.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sample.mcp.file.operation.service.FileOperationService;
import com.sample.mcp.file.operation.util.ResponseHelper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

public class StructuredDataService implements FileOperationService {

    private static final Logger logger = LoggerFactory.getLogger(StructuredDataService.class);
    private final String toolName;
    private final ObjectMapper objectMapper;

    public StructuredDataService(String toolName) {
        this.toolName = toolName;
        this.objectMapper = new ObjectMapper();
    }

    @Override
    public Map<String, Object> execute(Map<String, Object> arguments) {
        try {
            switch (toolName) {
                case "read_json":
                    return readJson(arguments);
                case "validate_json":
                    return validateJson(arguments);
                case "read_csv":
                    return readCsv(arguments);
                default:
                    return ResponseHelper.createErrorResponse("Unknown tool: " + toolName);
            }
        } catch (Exception e) {
            logger.error("Error executing {}: {}", toolName, e.getMessage(), e);
            return ResponseHelper.createErrorResponse("Error executing " + toolName + ": " + e.getMessage());
        }
    }

    private Map<String, Object> readJson(Map<String, Object> arguments) {
        String filePath = (String) arguments.get("filePath");
        
        try {
            Path path = Paths.get(filePath);
            if (!Files.exists(path) || !Files.isRegularFile(path)) {
                return ResponseHelper.createErrorResponse("File does not exist or is not a regular file: " + filePath);
            }

            String content = Files.readString(path);
            
            // Parse and pretty-print the JSON
            JsonNode jsonNode = objectMapper.readTree(content);
            String prettyJson = objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(jsonNode);
            
            StringBuilder result = new StringBuilder();
            result.append("JSON File: ").append(filePath).append("\n");
            result.append("File Size: ").append(ResponseHelper.formatFileSize(Files.size(path))).append("\n\n");
            result.append("Content:\n").append(prettyJson);

            return ResponseHelper.createSuccessResponse("JSON file read successfully", result.toString());
        } catch (JsonProcessingException e) {
            return ResponseHelper.createErrorResponse("Invalid JSON format: " + e.getMessage());
        } catch (IOException e) {
            return ResponseHelper.createErrorResponse("Failed to read JSON file: " + e.getMessage());
        }
    }

    private Map<String, Object> validateJson(Map<String, Object> arguments) {
        String filePath = (String) arguments.get("filePath");
        
        try {
            Path path = Paths.get(filePath);
            if (!Files.exists(path) || !Files.isRegularFile(path)) {
                return ResponseHelper.createErrorResponse("File does not exist or is not a regular file: " + filePath);
            }

            String content = Files.readString(path);
            
            try {
                JsonNode jsonNode = objectMapper.readTree(content);
                
                StringBuilder result = new StringBuilder();
                result.append("JSON Validation Results\n");
                result.append("File: ").append(filePath).append("\n");
                result.append("Status: VALID\n");
                result.append("File Size: ").append(ResponseHelper.formatFileSize(Files.size(path))).append("\n");
                
                // Analyze JSON structure
                result.append("JSON Type: ").append(getJsonType(jsonNode)).append("\n");
                if (jsonNode.isObject()) {
                    result.append("Object Fields: ").append(jsonNode.size()).append("\n");
                } else if (jsonNode.isArray()) {
                    result.append("Array Elements: ").append(jsonNode.size()).append("\n");
                }

                return ResponseHelper.createSuccessResponse("JSON validation completed", result.toString());
            } catch (JsonProcessingException e) {
                String result = String.format(
                    "JSON Validation Results\nFile: %s\nStatus: INVALID\nError: %s\nLine: %d\nColumn: %d",
                    filePath, e.getOriginalMessage(), 
                    e.getLocation() != null ? e.getLocation().getLineNr() : -1,
                    e.getLocation() != null ? e.getLocation().getColumnNr() : -1
                );
                
                return ResponseHelper.createSuccessResponse("JSON validation completed", result);
            }
        } catch (IOException e) {
            return ResponseHelper.createErrorResponse("Failed to validate JSON file: " + e.getMessage());
        }
    }

    private Map<String, Object> readCsv(Map<String, Object> arguments) {
        String filePath = (String) arguments.get("filePath");
        String delimiter = (String) arguments.get("delimiter");
        Integer maxRows = (Integer) arguments.get("maxRows");

        if (delimiter == null) delimiter = ",";
        int maxRowsToShow = maxRows != null ? maxRows : 100;

        try {
            Path path = Paths.get(filePath);
            if (!Files.exists(path) || !Files.isRegularFile(path)) {
                return ResponseHelper.createErrorResponse("File does not exist or is not a regular file: " + filePath);
            }

            List<String> lines = Files.readAllLines(path);
            if (lines.isEmpty()) {
                return ResponseHelper.createErrorResponse("CSV file is empty");
            }

            StringBuilder result = new StringBuilder();
            result.append("CSV File: ").append(filePath).append("\n");
            result.append("Total Lines: ").append(lines.size()).append("\n");
            result.append("Delimiter: '").append(delimiter).append("'\n");
            result.append("Showing: ").append(Math.min(maxRowsToShow, lines.size())).append(" lines\n\n");

            // Analyze header
            String[] headers = parseCsvLine(lines.get(0), delimiter);
            result.append("Columns (").append(headers.length).append("): ");
            result.append(String.join(", ", headers)).append("\n\n");

            // Show data
            int rowsToShow = Math.min(maxRowsToShow, lines.size());
            List<List<String>> tableData = new ArrayList<>();
            
            for (int i = 0; i < rowsToShow; i++) {
                String[] fields = parseCsvLine(lines.get(i), delimiter);
                tableData.add(Arrays.asList(fields));
            }

            // Format as table
            result.append(formatAsTable(tableData, headers.length));

            if (lines.size() > maxRowsToShow) {
                result.append("\n... (").append(lines.size() - maxRowsToShow).append(" more rows)");
            }

            return ResponseHelper.createSuccessResponse("CSV file read successfully", result.toString());
        } catch (IOException e) {
            return ResponseHelper.createErrorResponse("Failed to read CSV file: " + e.getMessage());
        }
    }

    // Helper methods
    private String getJsonType(JsonNode node) {
        if (node.isObject()) return "Object";
        if (node.isArray()) return "Array";
        if (node.isTextual()) return "String";
        if (node.isNumber()) return "Number";
        if (node.isBoolean()) return "Boolean";
        if (node.isNull()) return "Null";
        return "Unknown";
    }

    /**
     * Improved CSV parsing that handles quoted fields properly
     */
    private String[] parseCsvLine(String line, String delimiter) {
        List<String> fields = new ArrayList<>();
        StringBuilder currentField = new StringBuilder();
        boolean inQuotes = false;
        boolean quotesStarted = false;
        
        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            
            if (ch == '"') {
                if (inQuotes) {
                    // Check if this is an escaped quote (double quote)
                    if (i + 1 < line.length() && line.charAt(i + 1) == '"') {
                        currentField.append('"'); // Add the escaped quote
                        i++; // Skip the next quote
                    } else {
                        // End of quoted field
                        inQuotes = false;
                    }
                } else {
                    // Start of quoted field
                    inQuotes = true;
                    quotesStarted = true;
                }
            } else if (ch == delimiter.charAt(0) && !inQuotes) {
                // Field delimiter found outside quotes
                fields.add(currentField.toString().trim());
                currentField.setLength(0);
                quotesStarted = false;
            } else {
                // Regular character
                currentField.append(ch);
            }
        }
        
        // Add the last field
        fields.add(currentField.toString().trim());
        
        return fields.toArray(new String[0]);
    }

    private String formatAsTable(List<List<String>> data, int columnCount) {
        if (data.isEmpty()) return "";

        // Calculate column widths
        int[] widths = new int[columnCount];
        for (List<String> row : data) {
            for (int i = 0; i < Math.min(row.size(), columnCount); i++) {
                String cell = row.get(i);
                widths[i] = Math.max(widths[i], cell != null ? cell.length() : 0);
            }
        }

        StringBuilder table = new StringBuilder();
        for (int i = 0; i < data.size(); i++) {
            List<String> row = data.get(i);
            for (int j = 0; j < columnCount; j++) {
                String cell = j < row.size() && row.get(j) != null ? row.get(j) : "";
                table.append(String.format("%-" + (widths[j] + 2) + "s", cell));
            }
            table.append("\n");
            
            // Add separator after header
            if (i == 0 && data.size() > 1) {
                for (int j = 0; j < columnCount; j++) {
                    table.append("-".repeat(widths[j] + 2));
                }
                table.append("\n");
            }
        }
        return table.toString();
    }

    @Override
    public String getToolName() {
        return toolName;
    }

    @Override
    public boolean isValidArguments(Map<String, Object> arguments) {
        switch (toolName) {
            case "read_json":
            case "validate_json":
            case "read_csv":
                return arguments.containsKey("filePath");
            default:
                return false;
        }
    }
}
