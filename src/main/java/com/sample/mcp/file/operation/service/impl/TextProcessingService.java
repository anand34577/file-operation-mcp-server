package com.sample.mcp.file.operation.service.impl;

import com.sample.mcp.file.operation.service.FileOperationService;
import com.sample.mcp.file.operation.util.ResponseHelper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class TextProcessingService implements FileOperationService {

    private static final Logger logger = LoggerFactory.getLogger(TextProcessingService.class);
    private final String toolName;

    public TextProcessingService(String toolName) {
        this.toolName = toolName;
    }

    @Override
    public Map<String, Object> execute(Map<String, Object> arguments) {
        try {
            switch (toolName) {
                case "find_in_file":
                    return findInFile(arguments);
                case "replace_in_file":
                    return replaceInFile(arguments);
                case "compare_files":
                    return compareFiles(arguments);
                default:
                    return ResponseHelper.createErrorResponse("Unknown tool: " + toolName);
            }
        } catch (Exception e) {
            logger.error("Error executing {}: {}", toolName, e.getMessage(), e);
            return ResponseHelper.createErrorResponse("Error executing " + toolName + ": " + e.getMessage());
        }
    }

    private Map<String, Object> findInFile(Map<String, Object> arguments) {
        String filePath = (String) arguments.get("filePath");
        String searchText = (String) arguments.get("searchText");
        Boolean caseSensitive = (Boolean) arguments.get("caseSensitive");
        Boolean wholeWord = (Boolean) arguments.get("wholeWord");

        boolean caseSensitiveMode = caseSensitive != null && caseSensitive;
        boolean wholeWordMode = wholeWord != null && wholeWord;

        try {
            Path path = Paths.get(filePath);
            if (!Files.exists(path) || !Files.isRegularFile(path)) {
                return ResponseHelper.createErrorResponse("File does not exist or is not a regular file: " + filePath);
            }

            List<String> lines = Files.readAllLines(path);
            List<String> matches = new ArrayList<>();
            int totalMatches = 0;

            String searchPattern = wholeWordMode ? "\\b" + Pattern.quote(searchText) + "\\b" : Pattern.quote(searchText);
            int flags = caseSensitiveMode ? 0 : Pattern.CASE_INSENSITIVE;
            Pattern pattern = Pattern.compile(searchPattern, flags);

            for (int i = 0; i < lines.size(); i++) {
                String line = lines.get(i);
                Matcher matcher = pattern.matcher(line);
                int lineMatches = 0;
                
                while (matcher.find()) {
                    lineMatches++;
                    totalMatches++;
                }
                
                if (lineMatches > 0) {
                    matches.add(String.format("Line %d (%d matches): %s", i + 1, lineMatches, line.trim()));
                }
            }

            StringBuilder result = new StringBuilder();
            result.append("Search Results for: \"").append(searchText).append("\"\n");
            result.append("File: ").append(filePath).append("\n");
            result.append("Case Sensitive: ").append(caseSensitiveMode).append("\n");
            result.append("Whole Word: ").append(wholeWordMode).append("\n");
            result.append("Total Matches: ").append(totalMatches).append("\n\n");

            if (matches.isEmpty()) {
                result.append("No matches found.\n");
            } else {
                result.append("Matching lines:\n\n");
                for (String match : matches) {
                    result.append(match).append("\n");
                }
            }

            return ResponseHelper.createSuccessResponse("Text search completed", result.toString());
        } catch (IOException e) {
            return ResponseHelper.createErrorResponse("Failed to search in file: " + e.getMessage());
        }
    }

    private Map<String, Object> replaceInFile(Map<String, Object> arguments) {
        String filePath = (String) arguments.get("filePath");
        String searchText = (String) arguments.get("searchText");
        String replaceText = (String) arguments.get("replaceText");
        Boolean caseSensitive = (Boolean) arguments.get("caseSensitive");
        Boolean replaceAll = (Boolean) arguments.get("replaceAll");

        boolean caseSensitiveMode = caseSensitive != null && caseSensitive;
        boolean replaceAllMode = replaceAll == null || replaceAll; // Default to true

        try {
            Path path = Paths.get(filePath);
            if (!Files.exists(path) || !Files.isRegularFile(path)) {
                return ResponseHelper.createErrorResponse("File does not exist or is not a regular file: " + filePath);
            }

            String content = Files.readString(path);
            String originalContent = content;

            int flags = caseSensitiveMode ? 0 : Pattern.CASE_INSENSITIVE;
            Pattern pattern = Pattern.compile(Pattern.quote(searchText), flags);
            
            String newContent;
            int replacements;
            
            if (replaceAllMode) {
                newContent = pattern.matcher(content).replaceAll(Matcher.quoteReplacement(replaceText));
                Matcher matcher = pattern.matcher(content);
                replacements = 0;
                while (matcher.find()) {
                    replacements++;
                }
            } else {
                newContent = pattern.matcher(content).replaceFirst(Matcher.quoteReplacement(replaceText));
                replacements = pattern.matcher(content).find() ? 1 : 0;
            }

            if (replacements > 0) {
                Files.writeString(path, newContent);
            }

            String result = String.format(
                "Replace operation completed\nFile: %s\nSearch Text: \"%s\"\nReplace Text: \"%s\"\nReplacements Made: %d\nCase Sensitive: %s\nReplace All: %s",
                filePath, searchText, replaceText, replacements, caseSensitiveMode, replaceAllMode
            );

            return ResponseHelper.createSuccessResponse("Text replacement completed", result);
        } catch (IOException e) {
            return ResponseHelper.createErrorResponse("Failed to replace text in file: " + e.getMessage());
        }
    }

    private Map<String, Object> compareFiles(Map<String, Object> arguments) {
        String file1Path = (String) arguments.get("file1Path");
        String file2Path = (String) arguments.get("file2Path");
        Boolean ignoreWhitespace = (Boolean) arguments.get("ignoreWhitespace");

        boolean ignoreWhitespaceMode = ignoreWhitespace != null && ignoreWhitespace;

        try {
            Path path1 = Paths.get(file1Path);
            Path path2 = Paths.get(file2Path);

            if (!Files.exists(path1)) {
                return ResponseHelper.createErrorResponse("First file does not exist: " + file1Path);
            }
            if (!Files.exists(path2)) {
                return ResponseHelper.createErrorResponse("Second file does not exist: " + file2Path);
            }

            List<String> lines1 = Files.readAllLines(path1);
            List<String> lines2 = Files.readAllLines(path2);

            StringBuilder result = new StringBuilder();
            result.append("File Comparison\n");
            result.append("File 1: ").append(file1Path).append(" (").append(lines1.size()).append(" lines)\n");
            result.append("File 2: ").append(file2Path).append(" (").append(lines2.size()).append(" lines)\n");
            result.append("Ignore Whitespace: ").append(ignoreWhitespaceMode).append("\n\n");

            if (Files.isSameFile(path1, path2)) {
                result.append("Files are identical (same file).\n");
                return ResponseHelper.createSuccessResponse("File comparison completed", result.toString());
            }

            boolean filesIdentical = true;
            int maxLines = Math.max(lines1.size(), lines2.size());
            List<String> differences = new ArrayList<>();

            for (int i = 0; i < maxLines; i++) {
                String line1 = i < lines1.size() ? lines1.get(i) : null;
                String line2 = i < lines2.size() ? lines2.get(i) : null;

                if (ignoreWhitespaceMode) {
                    line1 = line1 != null ? line1.trim().replaceAll("\\s+", " ") : null;
                    line2 = line2 != null ? line2.trim().replaceAll("\\s+", " ") : null;
                }

                boolean linesEqual = (line1 == null && line2 == null) || 
                                   (line1 != null && line1.equals(line2));

                if (!linesEqual) {
                    filesIdentical = false;
                    differences.add(String.format("Line %d:", i + 1));
                    differences.add(String.format("  File 1: %s", line1 != null ? line1 : "<missing>"));
                    differences.add(String.format("  File 2: %s", line2 != null ? line2 : "<missing>"));
                    differences.add("");
                    
                    // Limit the number of differences shown
                    if (differences.size() > 100) {
                        differences.add("... (too many differences to show all)");
                        break;
                    }
                }
            }

            if (filesIdentical) {
                result.append("Files are identical.\n");
            } else {
                result.append("Files are different.\n\n");
                result.append("Differences:\n");
                for (String diff : differences) {
                    result.append(diff).append("\n");
                }
            }

            return ResponseHelper.createSuccessResponse("File comparison completed", result.toString());
        } catch (IOException e) {
            return ResponseHelper.createErrorResponse("Failed to compare files: " + e.getMessage());
        }
    }

    @Override
    public String getToolName() {
        return toolName;
    }

    @Override
    public boolean isValidArguments(Map<String, Object> arguments) {
        switch (toolName) {
            case "find_in_file":
                return arguments.containsKey("filePath") && arguments.containsKey("searchText");
            case "replace_in_file":
                return arguments.containsKey("filePath") && 
                       arguments.containsKey("searchText") && 
                       arguments.containsKey("replaceText");
            case "compare_files":
                return arguments.containsKey("file1Path") && arguments.containsKey("file2Path");
            default:
                return false;
        }
    }
}
