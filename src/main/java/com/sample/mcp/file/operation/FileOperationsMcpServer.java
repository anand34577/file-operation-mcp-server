package com.sample.mcp.file.operation;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sample.mcp.file.operation.factory.ServiceFactory;
import com.sample.mcp.file.operation.model.McpRequest;
import com.sample.mcp.file.operation.model.McpResponse;
import com.sample.mcp.file.operation.registry.ToolRegistry;
import com.sample.mcp.file.operation.service.FileOperationService;
import com.sample.mcp.file.operation.util.ResponseHelper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.util.*;

/**
 * Main MCP server class for file operations
 */
public class FileOperationsMcpServer {
    
    private static final Logger logger = LoggerFactory.getLogger(FileOperationsMcpServer.class);
    private static final ObjectMapper objectMapper = new ObjectMapper();
    private static final String SERVER_VERSION = "2.0.0";
    
    public static void main(String[] args) {
        logger.info("Starting File Operations MCP Server v{}", SERVER_VERSION);
        
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
             PrintWriter writer = new PrintWriter(System.out, true)) {
            
            String line;
            while ((line = reader.readLine()) != null) {
                try {
                    logger.debug("Received: {}", line);
                    McpRequest request = objectMapper.readValue(line, McpRequest.class);
                    McpResponse response = handleRequest(request);
                    String responseJson = objectMapper.writeValueAsString(response);
                    logger.debug("Sending: {}", responseJson);
                    writer.println(responseJson);
                    writer.flush();
                } catch (Exception e) {
                    logger.error("Error processing request: {}", e.getMessage(), e);
                    sendErrorResponse(writer, null, "Parse error: " + e.getMessage());
                }
            }
        } catch (IOException e) {
            logger.error("IO Error: {}", e.getMessage(), e);
            System.exit(1);
        }
    }
    
    private static McpResponse handleRequest(McpRequest request) {
        McpResponse response = new McpResponse();
        response.setId(request.getId());
        
        String method = request.getMethod();
        Map<String, Object> params = request.getParams() != null ? request.getParams() : new HashMap<>();
        
        logger.debug("Handling method: {}", method);
        
        try {
            switch (method) {
                case "initialize":
                    response.setResult(handleInitialize(params));
                    break;
                case "initialized":
                    response.setResult(new HashMap<>());
                    break;
                case "tools/list":
                    response.setResult(handleToolsList());
                    break;
                case "tools/call":
                    response.setResult(handleToolCall(params));
                    break;
                case "ping":
                    response.setResult(Map.of("status", "ok"));
                    break;
                default:
                    logger.warn("Unknown method: {}", method);
                    response.setError(Map.of(
                        "code", -32601,
                        "message", "Method not found: " + method
                    ));
            }
        } catch (Exception e) {
            logger.error("Error handling method {}: {}", method, e.getMessage(), e);
            response.setError(Map.of(
                "code", -32603,
                "message", "Internal error: " + e.getMessage()
            ));
        }
        
        return response;
    }
    
    private static Map<String, Object> handleInitialize(Map<String, Object> params) {
        logger.info("Initializing server with params: {}", params);
        
        String clientProtocolVersion = (String) params.get("protocolVersion");
        List<String> supportedVersions = Arrays.asList(
            "2024-11-05", "2025-06-18", "2025-03-25"
        );
        
        String protocolVersion = supportedVersions.contains(clientProtocolVersion) ? 
            clientProtocolVersion : "2024-11-05";
            
        logger.info("Using protocol version: {}", protocolVersion);
        
        Map<String, Object> capabilities = new HashMap<>();
        capabilities.put("tools", Map.of("listChanged", true));
        
        Map<String, Object> serverInfo = new HashMap<>();
        serverInfo.put("name", "File Operations MCP Server");
        serverInfo.put("version", SERVER_VERSION);
        
        Map<String, Object> result = new HashMap<>();
        result.put("capabilities", capabilities);
        result.put("serverInfo", serverInfo);
        result.put("protocolVersion", protocolVersion);
        
        return result;
    }
    
    private static Map<String, Object> handleToolsList() {
        return Map.of("tools", ToolRegistry.getAllTools());
    }
    
    @SuppressWarnings("unchecked")
    private static Map<String, Object> handleToolCall(Map<String, Object> params) {
        String toolName = (String) params.get("name");
        Map<String, Object> arguments = (Map<String, Object>) params.get("arguments");
        
        if (arguments == null) {
            arguments = new HashMap<>();
        }
        
        Optional<FileOperationService> serviceOpt = ServiceFactory.getService(toolName);
        if (serviceOpt.isPresent()) {
            FileOperationService service = serviceOpt.get();
            
            if (!service.isValidArguments(arguments)) {
                return ResponseHelper.createErrorResponse("Invalid arguments for tool: " + toolName);
            }
            
            return service.execute(arguments);
        } else {
            logger.warn("Unknown tool: {}", toolName);
            return ResponseHelper.createErrorResponse("Unknown tool: " + toolName);
        }
    }
    
    private static void sendErrorResponse(PrintWriter writer, Object id, String message) {
        try {
            McpResponse errorResponse = new McpResponse();
            errorResponse.setId(id);
            errorResponse.setError(Map.of("code", -32700, "message", message));
            writer.println(objectMapper.writeValueAsString(errorResponse));
            writer.flush();
        } catch (Exception e) {
            logger.error("Failed to send error response: {}", e.getMessage(), e);
        }
    }
}
