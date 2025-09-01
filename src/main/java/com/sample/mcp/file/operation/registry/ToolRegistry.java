package com.sample.mcp.file.operation.registry;

import com.sample.mcp.file.operation.model.Tool;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Registry for all available tools in the MCP server
 */
public class ToolRegistry {

    private static final List<Tool> TOOLS = List.of(
            // Basic File Operations
            new Tool("read_file", "Read contents from a text file",
                    Map.of("type", "object", "properties", Map.of(
                            "filePath", Map.of("type", "string", "description", "Path to the file to read")
                    ), "required", List.of("filePath"))),

            new Tool("create_file", "Create a new text file with content",
                    Map.of("type", "object", "properties", Map.of(
                            "filePath", Map.of("type", "string", "description", "Path for the new file"),
                            "content", Map.of("type", "string", "description", "Content to write to the file")
                    ), "required", List.of("filePath", "content"))),

            new Tool("write_file", "Write or append data to an existing file",
                    Map.of("type", "object", "properties", Map.of(
                            "filePath", Map.of("type", "string", "description", "Path to the file"),
                            "content", Map.of("type", "string", "description", "Content to write"),
                            "append", Map.of("type", "boolean", "description", "Whether to append or overwrite", "default", false)
                    ), "required", List.of("filePath", "content"))),

            new Tool("delete_file", "Delete a file",
                    Map.of("type", "object", "properties", Map.of(
                            "filePath", Map.of("type", "string", "description", "Path to the file to delete")
                    ), "required", List.of("filePath"))),

            // Directory Operations
            new Tool("create_directory", "Create a new directory",
                    Map.of("type", "object", "properties", Map.of(
                            "directoryPath", Map.of("type", "string", "description", "Path for the new directory")
                    ), "required", List.of("directoryPath"))),

            new Tool("delete_directory", "Delete a directory and its contents",
                    Map.of("type", "object", "properties", Map.of(
                            "directoryPath", Map.of("type", "string", "description", "Path to the directory to delete")
                    ), "required", List.of("directoryPath"))),

            new Tool("list_files", "List all files and directories in a directory",
                    Map.of("type", "object", "properties", Map.of(
                            "directoryPath", Map.of("type", "string", "description", "Path to the directory to list"),
                            "recursive", Map.of("type", "boolean", "description", "List files recursively", "default", false),
                            "includeHidden", Map.of("type", "boolean", "description", "Include hidden files", "default", false)
                    ), "required", List.of("directoryPath"))),

            // File Movement and Copying
            new Tool("copy_file", "Copy a file or directory to another location",
                    Map.of("type", "object", "properties", Map.of(
                            "sourcePath", Map.of("type", "string", "description", "Source file or directory path"),
                            "destinationPath", Map.of("type", "string", "description", "Destination path")
                    ), "required", List.of("sourcePath", "destinationPath"))),

            new Tool("move_file", "Move a file or directory to another location",
                    Map.of("type", "object", "properties", Map.of(
                            "sourcePath", Map.of("type", "string", "description", "Source file or directory path"),
                            "destinationPath", Map.of("type", "string", "description", "Destination path")
                    ), "required", List.of("sourcePath", "destinationPath"))),

            new Tool("rename_file", "Rename a file",
                    Map.of("type", "object", "properties", Map.of(
                            "oldPath", Map.of("type", "string", "description", "Current file path"),
                            "newPath", Map.of("type", "string", "description", "New file path")
                    ), "required", List.of("oldPath", "newPath"))),

            new Tool("rename_directory", "Rename a directory",
                    Map.of("type", "object", "properties", Map.of(
                            "oldPath", Map.of("type", "string", "description", "Current directory path"),
                            "newPath", Map.of("type", "string", "description", "New directory path")
                    ), "required", List.of("oldPath", "newPath"))),

            // File Information and Search
            new Tool("find_file", "Check if a file exists at a specific path",
                    Map.of("type", "object", "properties", Map.of(
                            "filePath", Map.of("type", "string", "description", "Path to search for")
                    ), "required", List.of("filePath"))),

            new Tool("get_file_info", "Get detailed information about a file or directory",
                    Map.of("type", "object", "properties", Map.of(
                            "filePath", Map.of("type", "string", "description", "Path to the file or directory")
                    ), "required", List.of("filePath"))),

            new Tool("search_files", "Search for files in a directory using pattern matching",
                    Map.of("type", "object", "properties", Map.of(
                            "directoryPath", Map.of("type", "string", "description", "Directory to search in"),
                            "pattern", Map.of("type", "string", "description", "Search pattern (regex)"),
                            "recursive", Map.of("type", "boolean", "description", "Search recursively", "default", false),
                            "caseSensitive", Map.of("type", "boolean", "description", "Case sensitive search", "default", false)
                    ), "required", List.of("directoryPath", "pattern"))),

            // Advanced File Operations
            new Tool("read_file_with_line_numbers", "Read file content with line numbers",
                    Map.of("type", "object", "properties", Map.of(
                            "filePath", Map.of("type", "string", "description", "Path to the file to read"),
                            "startLine", Map.of("type", "integer", "description", "Starting line number", "default", 1),
                            "endLine", Map.of("type", "integer", "description", "Ending line number (optional)")
                    ), "required", List.of("filePath"))),

            new Tool("calculate_checksum", "Calculate file checksum",
                    Map.of("type", "object", "properties", Map.of(
                            "filePath", Map.of("type", "string", "description", "Path to the file"),
                            "algorithm", Map.of("type", "string", "description", "Hash algorithm (MD5, SHA1, SHA256)", "default", "SHA256")
                    ), "required", List.of("filePath"))),

            new Tool("get_directory_size", "Calculate total size of a directory",
                    Map.of("type", "object", "properties", Map.of(
                            "directoryPath", Map.of("type", "string", "description", "Path to the directory"),
                            "includeHidden", Map.of("type", "boolean", "description", "Include hidden files in calculation", "default", false)
                    ), "required", List.of("directoryPath"))),

            new Tool("create_archive", "Create a ZIP archive from files or directories",
                    Map.of("type", "object", "properties", Map.of(
                            "sourcePath", Map.of("type", "string", "description", "Source file or directory path"),
                            "archivePath", Map.of("type", "string", "description", "Output archive path (.zip)"),
                            "compressionLevel", Map.of("type", "integer", "description", "Compression level 0-9", "default", 6)
                    ), "required", List.of("sourcePath", "archivePath"))),

            new Tool("count_lines", "Count lines, words, and characters in a text file",
                    Map.of("type", "object", "properties", Map.of(
                            "filePath", Map.of("type", "string", "description", "Path to the text file")
                    ), "required", List.of("filePath"))),

            // Text Processing
            new Tool("find_in_file", "Search for text within a file",
                    Map.of("type", "object", "properties", Map.of(
                            "filePath", Map.of("type", "string", "description", "Path to the file"),
                            "searchText", Map.of("type", "string", "description", "Text to search for"),
                            "caseSensitive", Map.of("type", "boolean", "description", "Case sensitive search", "default", false),
                            "wholeWord", Map.of("type", "boolean", "description", "Match whole words only", "default", false)
                    ), "required", List.of("filePath", "searchText"))),

            new Tool("replace_in_file", "Replace text within a file",
                    Map.of("type", "object", "properties", Map.of(
                            "filePath", Map.of("type", "string", "description", "Path to the file"),
                            "searchText", Map.of("type", "string", "description", "Text to search for"),
                            "replaceText", Map.of("type", "string", "description", "Text to replace with"),
                            "caseSensitive", Map.of("type", "boolean", "description", "Case sensitive search", "default", false),
                            "replaceAll", Map.of("type", "boolean", "description", "Replace all occurrences", "default", true)
                    ), "required", List.of("filePath", "searchText", "replaceText"))),

            // File Comparison
            new Tool("compare_files", "Compare two files and show differences",
                    Map.of("type", "object", "properties", Map.of(
                            "file1Path", Map.of("type", "string", "description", "Path to first file"),
                            "file2Path", Map.of("type", "string", "description", "Path to second file"),
                            "ignoreWhitespace", Map.of("type", "boolean", "description", "Ignore whitespace differences", "default", false)
                    ), "required", List.of("file1Path", "file2Path"))),

            // Batch Operations
            new Tool("batch_rename", "Rename multiple files using a pattern",
                    Map.of("type", "object", "properties", Map.of(
                            "directoryPath", Map.of("type", "string", "description", "Directory containing files to rename"),
                            "pattern", Map.of("type", "string", "description", "Pattern to match filenames"),
                            "replacement", Map.of("type", "string", "description", "Replacement pattern"),
                            "preview", Map.of("type", "boolean", "description", "Preview changes without applying", "default", true)
                    ), "required", List.of("directoryPath", "pattern", "replacement"))),

            // JSON and CSV Operations
            new Tool("read_json", "Read and pretty-print JSON file",
                    Map.of("type", "object", "properties", Map.of(
                            "filePath", Map.of("type", "string", "description", "Path to JSON file")
                    ), "required", List.of("filePath"))),

            new Tool("validate_json", "Validate JSON file syntax",
                    Map.of("type", "object", "properties", Map.of(
                            "filePath", Map.of("type", "string", "description", "Path to JSON file")
                    ), "required", List.of("filePath"))),

            new Tool("read_csv", "Read and display CSV file contents",
                    Map.of("type", "object", "properties", Map.of(
                            "filePath", Map.of("type", "string", "description", "Path to CSV file"),
                            "delimiter", Map.of("type", "string", "description", "CSV delimiter", "default", ","),
                            "maxRows", Map.of("type", "integer", "description", "Maximum rows to display", "default", 100)
                    ), "required", List.of("filePath")))
    );

    public static List<Tool> getAllTools() {
        return new ArrayList<>(TOOLS);
    }

    public static Optional<Tool> findTool(String name) {
        return TOOLS.stream()
                .filter(tool -> tool.getName().equals(name))
                .findFirst();
    }
}
