package com.sample.mcp.file.operation.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Map;

public class McpRequest {
    @JsonProperty("jsonrpc")
    private String jsonrpc = "2.0";

    private String method;

    @JsonProperty("id")
    private Object id;

    private Map<String, Object> params;

    public McpRequest() {
    }

    public McpRequest(String method, Map<String, Object> params) {
        this.method = method;
        this.params = params;
    }

    public String getJsonrpc() {
        return jsonrpc;
    }

    public void setJsonrpc(String jsonrpc) {
        this.jsonrpc = jsonrpc;
    }

    public String getMethod() {
        return method;
    }

    public void setMethod(String method) {
        this.method = method;
    }

    public Object getId() {
        return id;
    }

    public void setId(Object id) {
        this.id = id;
    }

    public Map<String, Object> getParams() {
        return params;
    }

    public void setParams(Map<String, Object> params) {
        this.params = params;
    }
}
