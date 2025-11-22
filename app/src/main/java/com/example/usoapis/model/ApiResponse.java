package com.example.usoapis.model;

import com.google.gson.annotations.SerializedName;
import java.util.Map;

public class ApiResponse {
    @SerializedName("message")
    private Map<String, Object> message;

    @SerializedName("status")
    private String status;

    public Map<String, Object> getMessage() {
        return message;
    }

    public void setMessage(Map<String, Object> message) {
        this.message = message;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}